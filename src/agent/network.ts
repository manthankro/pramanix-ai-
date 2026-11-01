// Bound decoded response bytes before parsing external metadata. No arbitrary URL proxy.
export async function readJsonBounded(
  response: Response,
  maximum = 262144,
): Promise<unknown> {
  const reader = response.body?.getReader();
  if (!reader)
    throw new Error("The metadata service returned an empty response.");
  const decoder = new TextDecoder();
  let bytes = 0;
  let content = "";
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > maximum)
        throw new Error("Metadata response too large. Use a smaller source.");
      content += decoder.decode(value, { stream: true });
    }
    content += decoder.decode();
    return JSON.parse(content);
  } finally {
    await reader.cancel().catch(() => {});
    reader.releaseLock();
  }
}
