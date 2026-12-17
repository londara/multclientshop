import "server-only";
import { cacheLife, cacheTag } from "next/cache";
import { connection } from "next/server";
import type { Category, Page, ProductCard, ProductDetail, Shop } from "./types";

const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8080";

async function read<T>(path: string): Promise<T | null> {
  const res = await fetch(`${BACKEND}/api/store${path}`);
  if (res.status === 404) return null;
  if (!res.ok) throw new Error(`Backend error ${res.status}: ${path}`);
  return res.json();
}

/** Kept for about one minute. The admin pages refresh it earlier with refreshShop(). */
async function readCached<T>(path: string): Promise<T | null> {
  "use cache";
  cacheLife("minutes");
  cacheTag("shop");
  return read<T>(path);
}

// connection() waits for a real visitor, so "npm run build" works without Spring Boot

export async function getShop() {
  await connection();
  const shop = await readCached<Shop>("/shop");
  if (!shop) throw new Error("The shop settings are missing");
  return shop;
}

export async function getCategories() {
  await connection();
  return (await readCached<Category[]>("/categories")) ?? [];
}

export type ProductQuery = { search?: string; categoryId?: number; sort?: string; page?: number; size?: number };

export async function getProducts(query: ProductQuery) {
  await connection();
  const params = new URLSearchParams();
  for (const [name, value] of Object.entries(query)) {
    if (value !== undefined && value !== "") params.set(name, String(value));
  }
  const path = `/products?${params}`;
  // Every search is different, so it is not kept
  const products = query.search ? await read<Page<ProductCard>>(path) : await readCached<Page<ProductCard>>(path);
  return products ?? { items: [], page: 0, size: 0, totalItems: 0, totalPages: 0 };
}

export async function getProduct(id: string) {
  await connection();
  if (!/^\d{1,15}$/.test(id)) return null;
  return readCached<ProductDetail>(`/products/${id}`);
}
