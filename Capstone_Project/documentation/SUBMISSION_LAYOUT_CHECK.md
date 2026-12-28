# Submission layout validation — 28 December 2026

The original university notice requests a single repository with Lab_Practice_Exercises and Capstone_Project. The latter contains Frontend, Backend, Database, README and project support files. Completed labs are copied as thematic source projects, with an index mapping all course topics. They are not claimed as separately tested day-by-day submissions.

## Fresh checks after reorganization

- PASS: Both required top-level directories and Capstone_Project/Frontend, Backend, Database and README.
- PASS: 112 previously tracked backend/frontend source and configuration files are byte-identical to checkpoint 04 in the new capstone locations.
- PASS: Maven reactor and module POM XML paths (7 capstone, 1 monolith lab, 6 microservice lab modules).
- PASS: Both Compose YAML files parse, local database mounts and Dockerfile paths exist, and local Dockerfile COPY sources exist.
- PASS: GitHub Actions workflow paths and JSON manifests for both capstone and lab frontend projects.
- PASS: Bash syntax checks on all four startup/test helper scripts.
- PASS: Node.js lab automated HTTP/stream/CSV test (1 test).
- PASS: TypeScript lab executed with Node's experimental type transformation; total 70000. This is an execution check, not a fresh tsc type-check.
- PASS: Git diff whitespace checks.

## Verification limits

This environment does not have Maven, a full JDK compiler, Docker, or preinstalled frontend dependencies. Java and frontend builds, real MySQL/Kafka runtime, and browser testing were not repeated after restructuring. Previous checkpoint 04 evidence is retained in TEST_REPORT.md and evidence/; the integrated source was unchanged. The repository is named WTN_Phase2_2300032775. Before submission verify the two source directories on GitHub and ensure the university reviewer can access the private repo. The optional CI template is stored under documentation/ci to keep only the required two directories at the root.
