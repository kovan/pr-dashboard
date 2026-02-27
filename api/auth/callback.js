import https from "node:https";

export default async function handler(req, res) {
  const { code, state } = req.query;

  if (!code) {
    return res.status(400).json({ error: "Missing code parameter" });
  }

  const postData = JSON.stringify({
    client_id: process.env.GITHUB_CLIENT_ID,
    client_secret: process.env.GITHUB_CLIENT_SECRET,
    code: code,
  });

  const options = {
    hostname: "github.com",
    path: "/login/oauth/access_token",
    method: "POST",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
      "Content-Length": Buffer.byteLength(postData),
      "User-Agent": "PR-Dashboard",
    },
  };

  return new Promise((resolve) => {
    const ghReq = https.request(options, (ghRes) => {
      let body = "";
      ghRes.on("data", (chunk) => (body += chunk));
      ghRes.on("end", () => {
        let data;
        try {
          data = JSON.parse(body);
        } catch (e) {
          res.status(500).json({
            error: "Failed to parse GitHub response",
            status: ghRes.statusCode,
            body: body.substring(0, 500),
          });
          return resolve();
        }

        if (data.error || !data.access_token) {
          res.status(400).json({
            github_error: data.error,
            github_description: data.error_description,
            github_status: ghRes.statusCode,
            sent_payload_length: postData.length,
          });
          return resolve();
        }

        res
          .setHeader("Content-Type", "text/html")
          .send(
            `<html><body><script>window.location.href = "/#/auth-callback?token=${data.access_token}";</script></body></html>`
          );
        resolve();
      });
    });

    ghReq.on("error", (err) => {
      res.status(500).json({ error: "Request failed", message: err.message });
      resolve();
    });

    ghReq.write(postData);
    ghReq.end();
  });
}
