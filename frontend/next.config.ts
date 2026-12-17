import { networkInterfaces } from "node:os";
import type { NextConfig } from "next";

const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8080";

// The addresses of this computer, so a phone on the same Wi-Fi can use "npm run dev"
const myAddresses = Object.values(networkInterfaces()).flatMap((list) => list ?? []).filter((a) => a.family === "IPv4").map((a) => a.address);

const nextConfig: NextConfig = {
  allowedDevOrigins: myAddresses,
  cacheComponents: true,
  partialPrefetching: true,
  images: { unoptimized: true }, // Spring Boot already makes the small copies
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },

  // The browser uses one address, so the login cookie works without CORS
  async rewrites() {
    return [
      { source: "/api/:path*", destination: `${BACKEND}/api/:path*` },
      { source: "/images/:path*", destination: `${BACKEND}/images/:path*` },
    ];
  },
};

export default nextConfig;
