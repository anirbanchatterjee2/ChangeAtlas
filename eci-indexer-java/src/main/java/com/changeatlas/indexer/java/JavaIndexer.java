package com.changeatlas.indexer.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.nodeTypes.NodeWithAnnotations;
import com.github.javaparser.ast.type.*;
import com.changeatlas.core.model.IndexerType;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * JavaParser-based structural extraction. Falls back when SCIP-Java cannot compile the repo.
 *
 * <p>Quality contract: this indexer is heuristic (no compilation). It reports
 * {@link IndexerType#JAVAPARSER}, {@code buildSucceeded=false}, and a reduced
 * {@code symbolResolutionRate}. Callers must NOT report JavaParser relationships as
 * compiler-confirmed.
 */
public class JavaIndexer {

  private static final Set<String> KAFKA_ANNOTATIONS =
      Set.of("org.springframework.kafka.annotation.KafkaListener",
             "org.springframework.kafka.annotation.KafkaHandler");

  private static final Set<String> REST_ANNOTATIONS =
      Set.of("org.springframework.web.bind.annotation.RestController",
             "org.springframework.web.bind.annotation.RequestMapping",
             "org.springframework.web.bind.annotation.GetMapping",
             "org.springframework.web.bind.annotation.PostMapping",
             "org.springframework.web.bind.annotation.PutMapping",
             "org.springframework.web.bind.annotation.DeleteMapping",
             "org.springframework.cloud.openfeign.FeignClient");

  private final JavaParser parser = new JavaParser();

  public JavaIndexResult index(Path repoRoot, String repository, String commitSha, String environment) {
    List<Path> javaFiles = listJavaFiles(repoRoot);
    List<JavaClass> classes = new ArrayList<>();
    int methods = 0;

    for (Path file : javaFiles) {
      try {
        String source = Files.readString(file);
        ParseResult<CompilationUnit> pr = parser.parse(source);
        if (!pr.isSuccessful() || pr.getResult().isEmpty()) {
          continue;
        }
        CompilationUnit cu = pr.getResult().get();
        String packageName = "";
        Optional<PackageDeclaration> pkg = cu.getPackageDeclaration();
        if (pkg.isPresent()) {
          packageName = pkg.get().getName().asString();
        }

        List<String> imports = new ArrayList<>();
        for (ImportDeclaration imp : cu.getImports()) {
          imports.add(imp.getNameAsString());
        }

        for (TypeDeclaration<?> td : cu.getTypes()) {
          JavaClass jc = extractClass(td, packageName, imports, file.toString());
          classes.add(jc);
          methods += jc.methods().size();
        }
      } catch (IOException e) {
        // skip unreadable file; continue indexing others
      }
    }

    double symbolResolutionRate = javaFiles.isEmpty() ? 0.0 : 0.55; // heuristic, reduced
    String note = "Indexed with JavaParser (no compilation). Symbol resolution is heuristic; "
        + "relationships are NOT compiler-confirmed.";

    return new JavaIndexResult(
        repository,
        commitSha,
        environment,
        IndexerType.JAVAPARSER,
        false,
        classes,
        classes.size(),
        methods,
        symbolResolutionRate,
        note
    );
  }

  private JavaClass extractClass(TypeDeclaration<?> td, String packageName,
                                 List<String> cuImports, String sourceFile) {
    String fqn = packageName.isEmpty() ? td.getNameAsString() : packageName + "." + td.getNameAsString();
    ClassKind kind = classifyKind(td);

    String superclass = null;
    List<String> interfaces = new ArrayList<>();
    if (td instanceof ClassOrInterfaceDeclaration coid) {
      if (coid.getExtendedTypes().size() > 0) {
        superclass = coid.getExtendedTypes().get(0).asString();
      }
      for (ClassOrInterfaceType itf : coid.getImplementedTypes()) {
        interfaces.add(itf.asString());
      }
    }

    List<JavaField> fields = new ArrayList<>();
    for (FieldDeclaration fd : td.getFields()) {
      for (VariableDeclarator vd : fd.getVariables()) {
        fields.add(new JavaField(
            vd.getNameAsString(),
            fd.getElementType().asString(),
            extractAnnotations(fd),
            fd.isStatic(),
            sourceFile,
            fd.getBegin().map(n -> n.line).orElse(null)
        ));
      }
    }

    List<JavaMethod> methods = new ArrayList<>();
    for (MethodDeclaration md : td.getMethods()) {
      List<String> paramTypes = new ArrayList<>();
      for (Parameter p : md.getParameters()) {
        paramTypes.add(p.getType().asString());
      }
      String signature = md.getNameAsString() + "(" + String.join(",", paramTypes) + ")";
      methods.add(new JavaMethod(
          md.getNameAsString(),
          signature,
          md.getType().asString(),
          paramTypes,
          extractAnnotations(md),
          md.isStatic(),
          md.isPublic(),
          sourceFile,
          md.getBegin().map(n -> n.line).orElse(null)
      ));
    }

    List<JavaAnnotation> annotations = extractAnnotations(td);

    return new JavaClass(
        fqn,
        td.getNameAsString(),
        packageName,
        kind,
        superclass,
        interfaces,
        fields,
        methods,
        cuImports,
        annotations,
        sourceFile
    );
  }

  private ClassKind classifyKind(TypeDeclaration<?> td) {
    if (td instanceof ClassOrInterfaceDeclaration coid) {
      if (coid.isInterface()) return ClassKind.INTERFACE;
      return ClassKind.CLASS;
    }
    if (td instanceof EnumDeclaration) return ClassKind.ENUM;
    if (td instanceof RecordDeclaration) return ClassKind.RECORD;
    if (td instanceof AnnotationDeclaration) return ClassKind.ANNOTATION;
    return ClassKind.CLASS;
  }

  private List<JavaAnnotation> extractAnnotations(NodeWithAnnotations<?> node) {
    List<JavaAnnotation> out = new ArrayList<>();
    for (AnnotationExpr ann : node.getAnnotations()) {
      String name = ann.getNameAsString();
      out.add(new JavaAnnotation(
          resolveFqn(name),
          name,
          null,
          ann.getBegin().map(n -> n.line).orElse(null)
      ));
    }
    return out;
  }

  private String resolveFqn(String simpleName) {
    // Best-effort: return simple name; full FQN resolution requires import tracking.
    return simpleName;
  }

  private List<Path> listJavaFiles(Path root) {
    List<Path> files = new ArrayList<>();
    try (Stream<Path> stream = Files.walk(root)) {
      stream.filter(Files::isRegularFile)
          .filter(p -> p.toString().endsWith(".java"))
          .forEach(files::add);
    } catch (IOException e) {
      return files;
    }
    return files;
  }

  /** Whether the given class is annotated with a Kafka listener annotation. */
  public boolean hasKafkaListener(JavaClass cls) {
    return cls.annotations().stream()
        .anyMatch(a -> KAFKA_ANNOTATIONS.contains(a.fullyQualifiedName())
            || KAFKA_ANNOTATIONS.contains(a.simpleName()));
  }

  /** Whether the given class is a REST controller / Feign client. */
  public boolean isRestComponent(JavaClass cls) {
    return cls.annotations().stream()
        .anyMatch(a -> REST_ANNOTATIONS.contains(a.fullyQualifiedName())
            || REST_ANNOTATIONS.contains(a.simpleName()));
  }

  public List<String> getImports(JavaClass cls) {
    return cls.imports();
  }
}
