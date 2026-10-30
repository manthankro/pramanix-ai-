import { getDocument, GlobalWorkerOptions } from "pdfjs-dist";
import workerUrl from "pdfjs-dist/build/pdf.worker.min.mjs?url";
GlobalWorkerOptions.workerSrc = workerUrl;
export async function extractPdf(file: File): Promise<string> {
  if (file.size > 10 * 1024 * 1024)
    throw new Error("Choose a PDF smaller than 10 MB.");
  const task = getDocument({
    data: new Uint8Array(await file.arrayBuffer()),
  });
  try {
    const document = await task.promise;
    if (document.numPages > 100)
      throw new Error("Choose a PDF with at most 100 pages.");
    let text = "";
    for (let n = 1; n <= document.numPages; n++) {
      const page = await document.getPage(n);
      const content = await page.getTextContent();
      const lines = content.items
        .map((item) =>
          "str" in item ? item.str + (item.hasEOL ? "\n" : " ") : "",
        )
        .join("");
      text += `\n\n[Page ${n}]\n${lines}`;
      if (text.length > 150000)
        throw new Error(
          "This document contains too much text. Upload a shorter section.",
        );
    }
    if (text.replace(/\[Page \d+\]/g, "").trim().length < 10)
      throw new Error(
        "No readable text was found. Scanned PDFs need OCR; paste extracted text instead.",
      );
    return text.trim();
  } finally {
    await task.destroy();
  }
}
