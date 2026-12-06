package com.changeatlas.indexer.maven;

import com.changeatlas.core.model.IndexerType;
import java.io.File;
import java.util.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/**
 * Maven POM dependency extraction. Parses pom.xml directly without running a build.
 *
 * <p>Extracts direct dependencies, parent POM, modules, and GAV. Internal/shared-library
 * dependencies are flagged when their GAV matches a known workspace artifact.
 */
public class MavenIndexer {

  private final Set<String> internalArtifacts; // "groupId:artifactId"

  public MavenIndexer(Set<String> internalArtifacts) {
    this.internalArtifacts = internalArtifacts != null ? internalArtifacts : Set.of();
  }

  public MavenModel parse(File pomFile) {
    try {
      DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
      dbf.setNamespaceAware(true);
      DocumentBuilder db = dbf.newDocumentBuilder();
      Document doc = db.parse(pomFile);
      doc.getDocumentElement().normalize();

      Element root = doc.getDocumentElement();
      String ns = root.getNamespaceURI();

      String groupId = getText(root, ns, "groupId");
      String artifactId = getText(root, ns, "artifactId");
      String version = getText(root, ns, "version");
      String packaging = getText(root, ns, "packaging");
      if (packaging == null) packaging = "jar";

      MavenParent parent = null;
      NodeList parents = getChildrenByTag(root, ns, "parent");
      if (parents.getLength() > 0) {
        Element pe = (Element) parents.item(0);
        parent = new MavenParent(
            getText(pe, ns, "groupId"),
            getText(pe, ns, "artifactId"),
            getText(pe, ns, "version"),
            getText(pe, ns, "relativePath")
        );
      }

      List<MavenDependency> dependencies = new ArrayList<>();
      NodeList deps = getChildrenByTag(root, ns, "dependencies");
      if (deps.getLength() > 0) {
        Element de = (Element) deps.item(0);
        NodeList depList = de.getElementsByTagNameNS(ns == null ? "*" : ns, "dependency");
        for (int i = 0; i < depList.getLength(); i++) {
          Element d = (Element) depList.item(i);
          String dg = getText(d, ns, "groupId");
          String da = getText(d, ns, "artifactId");
          String dv = getText(d, ns, "version");
          String scope = getText(d, ns, "scope");
          String optional = getText(d, ns, "optional");
          String key = dg + ":" + da;
          dependencies.add(new MavenDependency(dg, da, dv, scope,
              Boolean.parseBoolean(optional), internalArtifacts.contains(key)));
        }
      }

      List<String> modules = new ArrayList<>();
      NodeList mods = getChildrenByTag(root, ns, "modules");
      if (mods.getLength() > 0) {
        Element me = (Element) mods.item(0);
        NodeList modList = me.getElementsByTagNameNS(ns == null ? "*" : ns, "module");
        for (int i = 0; i < modList.getLength(); i++) {
          modules.add(modList.item(i).getTextContent().trim());
        }
      }

      return new MavenModel(groupId, artifactId, version, packaging, parent,
          dependencies, modules, pomFile.getAbsolutePath());
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse POM: " + pomFile, e);
    }
  }

  private String getText(Element parent, String ns, String tag) {
    NodeList nl = parent.getElementsByTagNameNS(ns == null ? "*" : ns, tag);
    if (nl.getLength() == 0) return null;
    return nl.item(0).getTextContent().trim();
  }

  private NodeList getChildrenByTag(Element parent, String ns, String tag) {
    return parent.getElementsByTagNameNS(ns == null ? "*" : ns, tag);
  }

  public IndexerType indexerType() {
    return IndexerType.JAVAPARSER; // placeholder; Maven indexing is structural
  }
}
