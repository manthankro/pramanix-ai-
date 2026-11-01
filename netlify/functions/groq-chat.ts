import type { Handler } from "@netlify/functions";
import { chat, ChatError } from "../../shared/chat";
export const handler: Handler = async (event) => {
  const headers = {
    "Content-Type": "application/json",
    "Cache-Control": "no-store",
  };
  if (event.httpMethod !== "POST")
    return {
      statusCode: 405,
      headers: { ...headers, Allow: "POST" },
      body: JSON.stringify({ error: "Method not allowed." }),
    };
  if ((event.body?.length || 0) > 262144)
    return {
      statusCode: 413,
      headers,
      body: JSON.stringify({ error: "Request body is too large." }),
    };
  let body: unknown;
  try {
    body = JSON.parse(event.body || "{}");
  } catch {
    return {
      statusCode: 400,
      headers,
      body: JSON.stringify({ error: "Invalid JSON request." }),
    };
  }
  try {
    return {
      statusCode: 200,
      headers,
      body: JSON.stringify(
        await chat(
          body,
          event.headers.authorization || event.headers.Authorization,
          fetch,
          event.headers["x-pramanix-access-token"] ||
            event.headers["X-Pramanix-Access-Token"],
        ),
      ),
    };
  } catch (e) {
    return {
      statusCode: e instanceof ChatError ? e.status : 500,
      headers,
      body: JSON.stringify({
        error: e instanceof ChatError ? e.message : "Unexpected server error.",
      }),
    };
  }
};
