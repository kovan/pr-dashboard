export default async function handler(request) {
  const url = new URL(request.url);
  const code = url.searchParams.get("code");
  const state = url.searchParams.get("state");

  if (!code) {
    return new Response("Missing code parameter", { status: 400 });
  }

  try {
    const tokenResponse = await fetch(
      "https://github.com/login/oauth/access_token",
      {
        method: "POST",
        headers: {
          Accept: "application/json",
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          client_id: process.env.GITHUB_CLIENT_ID,
          client_secret: process.env.GITHUB_CLIENT_SECRET,
          code: code,
        }),
      }
    );

    const data = await tokenResponse.json();

    if (data.error) {
      return new Response(
        `<html><body><script>window.location.href = "/#/?error=${encodeURIComponent(data.error_description || data.error)}";</script></body></html>`,
        { headers: { "Content-Type": "text/html" } }
      );
    }

    // Redirect back to the SPA with the token
    const origin = url.origin;
    return new Response(
      `<html><body><script>window.location.href = "/#/auth-callback?token=${data.access_token}";</script></body></html>`,
      { headers: { "Content-Type": "text/html" } }
    );
  } catch (err) {
    return new Response(
      `<html><body><script>window.location.href = "/#/?error=${encodeURIComponent("Authentication failed")}";</script></body></html>`,
      { headers: { "Content-Type": "text/html" } }
    );
  }
}
