import { Injectable } from '@angular/core';

/** Hands a file to the browser. A service so that specs can replace it. */
@Injectable({ providedIn: 'root' })
export class FileDownloader {
  save(content: Blob, fileName: string) {
    const url = URL.createObjectURL(content);
    const link = document.createElement('a');
    link.href = url;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(url);
  }
}

/** ASCII file name without extension, e.g. "Facturación 2.0" -> "facturacion-2-0". */
export function fileSlug(name: string): string {
  const slug = name
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
  return slug || 'project';
}
