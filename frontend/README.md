# Website (Next.js)

The shop for customers and the admin panel for the owner and staff. All data comes from the Spring Boot
backend in `../backend`.

New to the project? Start with the [development guide](../docs/DEVELOPMENT.html). The [Next.js guide](../docs/FRONTEND.html)
explains every page.

## Start

1. Start the backend first (see `../backend/README.md`). It runs on http://localhost:8080
2. In this folder:

```bash
npm install
npm run dev
```

| Page | Address |
| --- | --- |
| Shop | http://localhost:3000 |
| Admin panel | http://localhost:3000/admin |

Log in with the admin account of the backend. For a new shop, do this first: settings (phone, delivery fee,
delivery times), then categories, then products. Customers cannot order without a delivery time.

## Commands

| Command | Use |
| --- | --- |
| `npm run dev` | Work on the code. Changes show at once |
| `npm run lint` | Check the code rules |
| `npm run build` | Make the fast version, and check the types |
| `npm start` | Run the fast version (after `build`) |

## Settings

`.env.local` has two values. Copy `.env.example` if the file is missing.

- `BACKEND_URL`: the address of Spring Boot. After a change, run `npm run build` again, because the address is saved in the build.
- `ALERT_WEBHOOK_URL`: empty, or a Slack, Discord or Google Chat webhook that starts with `https://`. Then a page that fails on the
  server sends a short chat message: the time, the page, the kind and the error code. Never the error text, cookies or the query.
  At most one message in 10 minutes. Keep this address private.

## Folders

```text
src/
  app/
    (store)/(main)/   Shop pages with the full header and footer: home, products, care, order tracking
    (store)/checkout/ Checkout, with a small header
    admin/login/      Login page
    admin/(panel)/    Admin pages (login needed)
  components/
    store/            Parts of the shop
    admin/            Parts of the admin panel
    shared/           Parts for both: form fields, windows, photos, search
    ui/               shadcn/ui components: button, input, table, ...
  proxy.ts            Checks the login before an admin page opens
  instrumentation.ts  Logs server errors with their code, and sends the chat alert
  lib/
    store-api.ts      Reads shop data on the server, kept for about one minute
    client-api.ts     Sends requests from the browser
    use-api.ts        Loading and saving in a component
    types.ts          The data shapes of the backend
    cart.ts           The cart, saved in the browser
```

## Design

The design comes from the Stitch screens in `../stitch_khmer_plant_shop_homepage`. It uses
[shadcn/ui](https://ui.shadcn.com) with Tailwind CSS.

- Colors are at the top of `src/app/globals.css`. Change a color there and it changes everywhere.
- Sizes of buttons and fields are in `src/components/ui`. This code belongs to the project, so you can edit it.
- Add another component with `npx shadcn add name`. Answer "no" if it asks to overwrite a file, because the
  files here are already changed to fit the design.
- Every page works from 320 px wide. Below 1280 px the admin tables become cards.

## How it works with the backend

- The browser only talks to Next.js. Next.js passes `/api` and `/images` to Spring Boot (`next.config.ts`),
  so the login cookie works and no CORS setting is needed.
- The login is a JWT in a cookie that scripts cannot read. Never save the token in `localStorage`.
- `src/proxy.ts` runs before every admin page. It asks Spring Boot if the JWT is valid, and opens the login page
  if it is not. `localhost` and the Wi-Fi address have separate logins, because cookies belong to one address.
- Prices, stock and rights are always checked by Spring Boot. The cart only remembers sizes and amounts.
- After an admin change, `updateShop()` refreshes the shop pages at once.
- Every message after a click is a toast with the shadcn `Alert` component: `notify("...")` for success.
  `useAction` shows failed actions by itself. Errors of one field also stay in red under the field.
- `npm run build` does not need the backend to be running.
- When a page breaks, `app/error.tsx` shows a friendly page with the error code (លេខកូដ). If the main layout itself
  breaks, `app/global-error.tsx` does the same with plain styles. The website log has a line `[error] ... digest=` with
  the same code, so a reported error is easy to find. A server error from Spring Boot shows its request id in the toast.

This project uses Next.js 16. Its rules are different from older versions: read the guides in
`node_modules/next/dist/docs/` before you change how pages load data.

## Open it on a phone

The phone and the computer must use the same Wi-Fi. Run `npm run dev`, then open the "Network" address that
it shows, for example `http://192.168.1.20:3000`. If it does not open, allow Node.js in the Windows firewall.
