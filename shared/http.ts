import type { IncomingMessage, ServerResponse } from "node:http";
// Only the request/response surface used by our Node serverless handlers.
// The hosting platform supplies these methods; no deployment SDK is needed at runtime.
export interface ApiRequest extends IncomingMessage {
  body?: unknown;
}
export interface ApiResponse extends ServerResponse {
  status(code: number): this;
  json(value: unknown): this;
}
