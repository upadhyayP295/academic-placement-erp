# Placement ERP — 8.4
Standalone local project. Requires Java 21, Maven, Node 22 and npm. Create a NEW Google Cloud project, configure Google Auth Platform Branding and External Audience, add both test accounts, create Web application OAuth client with authorized redirect URI http://localhost:8080/login/oauth2/code/google. In the project root run:
```bash
read -rp 'Client ID: ' GOOGLE_CLIENT_ID; export GOOGLE_CLIENT_ID
read -rsp 'Client secret: ' GOOGLE_CLIENT_SECRET; echo; export GOOGLE_CLIENT_SECRET
read -rp 'Admin Gmail: ' ADMIN_EMAIL; export ADMIN_EMAIL
bash run-local.sh
```
Visit http://localhost:8080. Stop other apps using this port. Admin is the outreach employee; all other authenticated accounts are read-only. Local H2 database persists in data/placement; no separate DB server. Never submit secrets or local data.
## Demo checklist
1. Admin login, create Google offer with two domains and two specialisations, grade 7.5, intake 10.
2. Create another offer with all optional fields empty; list should show no restrictions.
3. Try negative intake or grade above 10; form rejects. Backend also checks values and invalid master IDs (400).
4. Logout, normal account login, verify offers visible but creation absent; admin POST endpoint requires ADMIN role.
5. Restart, verify offers persist. SQL files initialize the reference data on startup.
## Scope
Organisation, domain and specialisation master data are fictional seeds. No applications/selection features (other use cases). CGPA scale /10 assumed. Database schema provisional pending official reference. Spring JDBC rather than JPA. Build/runtime and live OAuth require verification on user's machine.
