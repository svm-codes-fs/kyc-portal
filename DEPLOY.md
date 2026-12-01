# Deploying the KYC Portal (Render + Vercel)

```
Browser ──> Vercel (Angular app)  ──/api/...──>  Render (Spring Boot + H2)
            kyc-portal.vercel.app                 kyc-portal-api.onrender.com
```

- **Render** runs the Java backend from the `Dockerfile`, using the settings in `render.yaml`.
- **Vercel** builds and hosts the Angular app using `vercel.json`. Every request to `/api/...` is
  forwarded to the Render backend, so the browser only ever talks to Vercel (no CORS problems).

Both are free. You need one GitHub account; you sign in to Render and Vercel with it.

## Step 1 – Put the code on GitHub

1. Go to https://github.com/new, name the repository `kyc-portal`, choose **Private** or **Public**,
   and do **not** add a README, .gitignore or licence. Click **Create repository**.
2. In a terminal in the `kyc-portal-improved` folder, run (replace `YOUR-NAME`):

```
git remote add origin https://github.com/YOUR-NAME/kyc-portal.git
git push -u origin main
```

A GitHub sign-in window may open the first time.

## Step 2 – Backend on Render

1. Sign in at https://dashboard.render.com with GitHub.
2. Click **New → Blueprint**, pick the `kyc-portal` repository, and click **Apply**.
   Render reads `render.yaml` and creates the web service `kyc-portal-api`.
3. Wait for the first build (about 5–10 minutes). When it shows **Live**, copy its URL,
   e.g. `https://kyc-portal-api.onrender.com`.
4. Check it: open `<that URL>/api/kyc/stats`. You should see `{"total":6,...}`.

**If your URL is different** from `https://kyc-portal-api.onrender.com` (Render adds a suffix when the
name is taken), open `vercel.json`, replace that address in the `/api/:path*` rule, then commit and push:

```
git commit -am "Point Vercel at my Render URL"
git push
```

## Step 3 – Frontend on Vercel

1. Sign in at https://vercel.com with GitHub.
2. Click **Add New… → Project**, import the `kyc-portal` repository.
3. Leave every setting as it is (they come from `vercel.json`) and click **Deploy**.
4. Open the address Vercel gives you, e.g. `https://kyc-portal.vercel.app`, and sign in with
   `admin` / `admin123`.

From now on, every `git push` redeploys both sites automatically.

## Things to know

- **The free Render server sleeps** after 15 minutes without visits. The first page load after that
  can take up to a minute, and may show "Cannot reach the server". Wait a moment and click Retry.
  Open the site a minute before showing it to your teacher.
- **Data resets** when Render restarts or redeploys the server (the free tier has no permanent disk).
  The 6 sample records come back each time. Your laptop copy keeps its own data in `data/`.
- **The login is demo-only.** Anyone who finds the backend URL can change or delete records through
  the API. Do not enter real customer documents in the deployed copy.
- **Running on your laptop is unchanged:** `mvnw.cmd spring-boot:run` and `npm start`. The file
  `proxy.conf.json` forwards `/api` to `localhost:8080` while developing.
