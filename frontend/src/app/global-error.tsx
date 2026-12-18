"use client";

// Shown only when the main layout itself breaks. It replaces the whole page, so it has its own
// <html> and <body>, and plain styles: the shop's CSS and fonts may not be loaded here.
// Only the error "digest" is shown. Never the error text, which may hold private details.
export default function GlobalError({ error, retry }: { error: unknown; retry: () => void }) {
  const digest = typeof error === "object" && error !== null && "digest" in error ? String(error.digest) : "";
  return (
    <html lang="km">
      <body style={{ margin: 0, fontFamily: "system-ui, sans-serif", background: "#f7f5ef", color: "#1f2a1f" }}>
        <title>មានបញ្ហាកើតឡើង | សួនធម្មជាតិ</title>
        <main
          style={{
            minHeight: "100vh",
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
            gap: 16,
            padding: 16,
            textAlign: "center",
          }}
        >
          <h1 style={{ fontSize: 28, margin: 0 }}>មានបញ្ហាកើតឡើង</h1>
          <p style={{ margin: 0, maxWidth: 480, color: "#5b665b" }}>
            ហាងមិនអាចបើកបានទេនៅពេលនេះ។ សូមរង់ចាំបន្តិច ហើយព្យាយាមម្តងទៀត។
          </p>
          {digest && <p style={{ margin: 0, fontSize: 13, color: "#5b665b" }}>លេខកូដ {digest}</p>}
          <button
            type="button"
            onClick={() => retry()}
            style={{
              minHeight: 44,
              padding: "0 20px",
              border: 0,
              borderRadius: 8,
              background: "#2f5d3a",
              color: "#fff",
              fontSize: 16,
              cursor: "pointer",
            }}
          >
            ព្យាយាមម្តងទៀត
          </button>
        </main>
      </body>
    </html>
  );
}
