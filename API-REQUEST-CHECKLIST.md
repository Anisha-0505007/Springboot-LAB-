# DevConnect API request checklist

Use Postman with `baseUrl` set to `http://localhost:8080`. The app uses the
PostgreSQL database configured in `application.properties`; set credentials
before starting it:

```powershell
$env:DB_USERNAME = "<database-user>"
$env:DB_PASSWORD = "<database-password>"
.\mvnw.cmd spring-boot:run
```

Run the requests in order, recording each created ID for later requests.

## Developers

- [ ] **Create** — `POST {{baseUrl}}/api/v1/developers`<br>
  JSON: `{"name":"Review Developer","email":"review-unique@example.com","phoneNumber":"+1-555-101-2020","bio":"API review profile","city":"Toronto","yearsOfExperience":4,"skills":["Java"]}`<br>
  Expect `201`; save `developerId`.
- [ ] **Read and list** — `GET {{baseUrl}}/api/v1/developers/{{developerId}}` and `GET {{baseUrl}}/api/v1/developers`<br>
  Expect `200`; verify the created developer and DTO fields.
- [ ] **Full update** — `PUT {{baseUrl}}/api/v1/developers/{{developerId}}`<br>
  Send the complete developer payload with changed `name`, `bio`, and `city`. Expect `200` and verify all supplied fields.
- [ ] **Partial update** — `PATCH {{baseUrl}}/api/v1/developers/{{developerId}}`<br>
  JSON: `{"city":"Montreal"}`. Expect `200`; verify `city` changed and fields such as `email` and `bio` remain unchanged.
- [ ] **Skill search** — `GET {{baseUrl}}/api/v1/developers/search?skill=Java`<br>
  Expect `200` and the created developer. Search for a skill not assigned to any developer; expect `204`.
- [ ] **Projects by developer** — `GET {{baseUrl}}/api/v1/developers/{{developerId}}/projects`<br>
  Expect `200` if the developer owns or joins a project; otherwise expect `204`.
- [ ] **Conflict and missing ID** — repeat the create request with the same email or phone; expect `409`. Request `GET {{baseUrl}}/api/v1/developers/999999999`; expect `404` (assuming that ID is unused).

## Projects

- [ ] **Create** — `POST {{baseUrl}}/api/v1/projects`<br>
  JSON: `{"title":"Review Project","description":"API review project","status":"OPEN","ownerId":{{developerId}},"skills":["Java"]}`<br>
  Expect `201`; save `projectId`.
- [ ] **Read and list** — `GET {{baseUrl}}/api/v1/projects/{{projectId}}` and `GET {{baseUrl}}/api/v1/projects`<br>
  Expect `200`; verify the response uses project DTO fields, not nested entity graphs.
- [ ] **Full update** — `PUT {{baseUrl}}/api/v1/projects/{{projectId}}`<br>
  Send the complete project payload with an updated description and status. Expect `200`.
- [ ] **Partial update** — `PATCH {{baseUrl}}/api/v1/projects/{{projectId}}`<br>
  JSON: `{"description":"Partially updated description"}`. Expect `200`; verify title, owner, status, and skills are unchanged.
- [ ] **Skill search** — `GET {{baseUrl}}/api/v1/projects/search?skill=Java`<br>
  Expect `200` and the created project. Search for a skill not assigned to any project; expect `204`.
- [ ] **Projects by developer** — `GET {{baseUrl}}/api/v1/projects/developer/{{developerId}}`<br>
  Expect `200` and the created project once, even if it matches both ownership and membership; otherwise expect `204`.
- [ ] **Conflict and missing ID** — create another project with the same title and owner; expect `409`. Request `GET {{baseUrl}}/api/v1/projects/999999999`; expect `404` (assuming that ID is unused).

## Persistence check

- [ ] Restart the application without recreating the database.
- [ ] Repeat the developer and project `GET` requests. Confirm their IDs and updated values still exist.
