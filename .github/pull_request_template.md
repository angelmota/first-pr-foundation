## Summary

<!-- What changed and why (1–3 sentences). -->

## Test plan

- [ ] Tests added or updated for behavior change ([docs/TESTING.md](../docs/TESTING.md))
- [ ] `cd api && mvn verify` — API or worker changes
- [ ] `cd web-public && npm test` / `cd web-admin && npm test` — frontend changes
- [ ] `cd e2e && npm test` — user-facing flows or cross-stack changes (stack must be up)
- [ ] OpenAPI snapshot regenerated if REST contract changed (`mvn -Dopenapi.update=true -Dtest=OpenApiSnapshotTest test`)
