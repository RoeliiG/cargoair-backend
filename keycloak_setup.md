# Setting up Keycloak

The cargo-air API only accepts requests that carry an access token issued by
Keycloak, and the React app logs its users in through Keycloak. This guide sets
up the realm, its three roles, a test user per role and the two clients.

| What     | Value                                    |
|----------|------------------------------------------|
| Keycloak | http://localhost:8180 (admin / admin)    |
| Realm    | `cargoair`                               |
| Issuer   | http://localhost:8180/realms/cargoair    |
| Clients  | `cargoair-api` (confidential, for the `.http` files), `cargoair-frontend` (public, for the React app) |

## 1. Start Keycloak

Keycloak is part of the infrastructure compose file:

```bash
(cd infrastructure && docker compose up -d)
```

It runs as `idp_keycloak` in dev mode (`start-dev`, plain HTTP) on port 8180.
Its realms, clients and users are stored in the MySQL database of the
`idp_mysql` container (data in `infrastructure/idp_mysql_data`, not in Git), so
they survive removing and recreating the Keycloak container, but a fresh clone
starts without a realm. Open http://localhost:8180 and log in with
`admin` / `admin`.

> The application, the React app and the `.http` files must all reach Keycloak
> on the **same** URL, `http://localhost:8180`: the issuer in every token is
> derived from it, and the application rejects tokens whose issuer differs from
> `spring.security.oauth2.resourceserver.jwt.issuer-uri`.

## 2. Create the realm

1. Open the realm dropdown at the top left (it says *Keycloak* or *master*) and
   choose **Create realm**.
2. **Realm name**: `cargoair`.
3. **Create**.

Do everything below inside the `cargoair` realm.

## 3. Create the realm roles

The application reads the **realm roles** from the access token
(`realm_access.roles`) and turns each one into a Spring authority
`ROLE_<role>`, see `config/KeycloakRealmRoleConverter`. So
`hasRole('flight_planner')` matches the realm role `flight_planner`.

| Realm role       | May change                                                              |
|------------------|-------------------------------------------------------------------------|
| `flight_planner` | delays (register, correct, remove), actual departure and arrival        |
| `load_planner`   | ULD positions (give, take off), load check, declaring the load final     |
| `admin`          | the flight policy and the load policy, the simulator (`dev` profile)    |

Every role may read flights, loads, the floor plan, the delay codes and the
policies. A token without one of these roles gets `403` everywhere.

1. **Realm roles** → **Create role**.
2. **Role name**: `flight_planner`, **Save**.
3. Again for `load_planner` and `admin`.

Keycloak puts the realm roles in the access token through the `roles` client
scope, a default scope of every client. Leave it assigned, and leave
**Always use lightweight access token** off on both clients, or the roles are
missing from the token.

## 4. Create the users

| User            | Password   | First name | Realm role       |
|-----------------|------------|------------|------------------|
| `flightplanner` | `password` | Roel       | `flight_planner` |
| `loadplanner`   | `password` | Andu       | `load_planner`   |
| `admin`         | `password` | John       | `admin`          |

This `admin` is a user of the `cargoair` realm, not the Keycloak administrator
of the `master` realm.

For each of them:

1. **Users** → **Create new user**.
2. **Username**: `flightplanner` (then `loadplanner`, `admin`). Fill in email,
   first and last name, and switch **Email verified** on. Keycloak would
   otherwise ask for this profile data at the first login, and the React app
   shows the first name.
3. **Create**.
4. Tab **Credentials** → **Set password**: `password`. Switch **Temporary**
   off, then **Save**.
5. Tab **Role mapping** → **Assign role** → **Filter by realm roles**, select
   the role from the table, **Assign**.

## 5. Create the client for the API: `cargoair-api`

The client id is the **audience** the application checks (`aud` in the token,
`spring.security.oauth2.resourceserver.jwt.audiences`). A developer logs in
with it, with the password grant, to call the API from the IntelliJ HTTP
client (`src/test/http`).

1. **Clients** → **Create client**.
2. **General settings**
   - **Client type**: `OpenID Connect`
   - **Client ID**: `cargoair-api`
   - **Next**
3. **Capability config**
   - **Client authentication**: **On** (a confidential client, it has a secret)
   - **Authentication flow**: only **Direct access grants** checked (the
     password grant). Uncheck *Standard flow*.
   - **Next**
4. **Login settings**: no redirect URIs, the password grant has no redirect.
   **Save**.

> The password grant hands the user's password to the client. It is here only
> to get a token from a `.http` file in one request. The React app uses the
> authorization code flow with PKCE (step 6).

### 5.1 Put the client in its own audience

Keycloak does not put a client in the `aud` of its own tokens, so add a mapper:

1. Open `cargoair-api` → tab **Client scopes** → `cargoair-api-dedicated`.
2. **Configure a new mapper** (or **Add mapper** → **By configuration**) →
   **Audience**.
3. **Name**: `audience cargoair-api`, **Included Client Audience**:
   `cargoair-api`, **Add to access token**: **On**.
4. **Save**.

### 5.2 Keep the secret out of Git

Tab **Credentials**: copy the **Client Secret** into
`src/test/http/http-client.private.env.json`:

```json
{
  "dev": {
    "client-secret": "<the client secret>",
    "password": "password"
  }
}
```

That file is in `.gitignore`; never commit a secret.

## 6. Create the client for the React app: `cargoair-frontend`

The React app runs in the browser and cannot keep a secret, so it is a
**public** client that logs in with the authorization code flow and PKCE.

1. **Clients** → **Create client**.
2. **General settings**
   - **Client type**: `OpenID Connect`
   - **Client ID**: `cargoair-frontend`
   - **Next**
3. **Capability config**
   - **Client authentication**: **Off** (public)
   - **Authentication flow**: only **Standard flow** checked (authorization
     code). Uncheck *Direct access grants*.
   - **PKCE Method**: `S256`. Keycloak then refuses a login without a code
     challenge.
   - **Next**
4. **Login settings**
   - **Valid redirect URIs**: `http://localhost:5173/*`
   - **Valid post logout redirect URIs**: `http://localhost:5173/*`
   - **Web origins**: `http://localhost:5173` (CORS between the app and
     Keycloak)
   - **Save**

### 6.1 Put the API in the audience of the app's tokens

The app sends its token to the API, and the API only accepts tokens for
`cargoair-api`. Add the same mapper here:

1. Open `cargoair-frontend` → tab **Client scopes** →
   `cargoair-frontend-dedicated`.
2. **Configure a new mapper** → **Audience**.
3. **Name**: `audience cargoair-api`, **Included Client Audience**:
   `cargoair-api`, **Add to access token**: **On**.
4. **Save**.


## Troubleshooting

| Symptom                                              | Cause                                                                 |
|------------------------------------------------------|-----------------------------------------------------------------------|
| `401` with `invalid_token`, *aud claim is not valid* | The audience mapper on the client that asked for the token is missing  |
| `401` with *iss claim is not valid*                  | The token came from a different URL than `http://localhost:8180`, or another realm |
| `unauthorized_client` on the password grant          | The client secret does not match the one on the **Credentials** tab, or **Direct access grants** is not enabled on `cargoair-api` |
| `401` after it worked before                         | The token expired: log in again                                       |
| `403 Forbidden`                                      | The user lacks the role for that action, see step 3                   |
| `hasRole(...)` never matches                         | The role is a client role instead of a realm role, it is not assigned, or lightweight access tokens are on |
| *Invalid parameter: redirect_uri* on the login page  | The redirect URI of `cargoair-frontend` is not `http://localhost:5173/*` |
| The app gets a CORS error from Keycloak              | **Web origins** of `cargoair-frontend` is missing `http://localhost:5173` |
