# ADR-0006: Entity resolution and workspace manifest

Status: Accepted (greenfield)

## Context

"Loan Service" appears as a Feign `name=`, an OpenAPI `servers` URL, a Helm release, and a repo name — four different strings for one service. The brief has an environment manifest but nothing answering "what is a service, which repo/module owns it, what aliases does it have, who owns it, which access group guards it."

## Decision

Extend the environment manifest into a **workspace manifest**:

```yaml
workspaces:
  - repo: customer-service
    services:
      - name: customer-service
        aliases: [customer-svc, CustomerService]
        owner: team-payments
        accessGroup: payments-platform
    environments:
      - name: PROD
        profiles: [prod]
        helmValues: [deployment/values-prod.yaml]
```

Unmatched names surface as `UNRESOLVED`, never guessed. Entity resolution produces canonical service IDs used by edges.
