# Workspace Manifest — entity resolution and environment configuration

Status: Phase 0, human review pending (golden fixtures)

## Purpose

Maps repo names, service aliases, owners, access groups, and environment-specific configuration. Provides canonical service IDs used by edges so that "customer-service" in a Feign `name=`, an OpenAPI `servers` URL, a Helm release, and a repo name all resolve to one entity.

## Schema

```yaml
workspaces:
  - repo: customer-service
    path: ./fixtures/customer-service
    services:
      - name: customer-service
        aliases: [customer-svc, CustomerService, customersvc]
        owner: team-payments
        accessGroup: payments-platform
        module: customer-service
    environments:
      - name: PROD
        profiles: [prod]
        helmValues: [deployment/values-prod.yaml]
        configMaps: [customer-config-prod]
      - name: UAT
        profiles: [uat]
        helmValues: [deployment/values-uat.yaml]
        configMaps: [customer-config-uat]

  - repo: loan-service
    path: ./fixtures/loan-service
    services:
      - name: loan-service
        aliases: [loan-svc, LoanService]
        owner: team-lending
        accessGroup: lending-platform
    environments:
      - name: PROD
        profiles: [prod]
        helmValues: [deployment/values-prod.yaml]

  - repo: customer-analytics
    path: ./fixtures/customer-analytics
    services:
      - name: customer-analytics
        aliases: [analytics-svc, CustomerAnalytics]
        owner: team-insights
        accessGroup: insights-platform
    environments:
      - name: PROD
        profiles: [prod]
        helmValues: [deployment/values-prod.yaml]

  - repo: shared-customer-model
    path: ./fixtures/shared-customer-model
    services: []
    environments: []
    # shared Maven library; no runtime service, owned by team-payments
    owner: team-payments
    accessGroup: payments-platform

accessGroups:
  payments-platform:
    members: [team-payments, platform-infra]
  lending-platform:
    members: [team-lending, platform-infra]
  insights-platform:
    members: [team-insights, platform-infra]
```

## Entity resolution rules

1. Canonical service ID = `<repo>::<service-name>`.
2. Aliases resolved against the workspace manifest; unmatched names → `UNRESOLVED`, never guessed.
3. A service owns exactly one repo; a repo may own zero or more services (shared libs own none).
4. Access groups gate graph queries: a user learns nothing about a restricted repo merely because another repo depends on it.
5. Environment-specific config is kept separate; PROD is the default target; unresolved references preserved and reported.

## Access control baseline

Every graph row carries `access_scope` (the owning access group). Cross-access-boundary dependencies return a redacted finding (`service=REDACTED`, `reason=ACCESS_RESTRICTED`, `routeTo=authorized-owner`).
