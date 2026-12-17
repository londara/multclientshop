# សួនធម្មជាតិ Online Shop: Proposal and System Logic

**Status:** Draft for review
**Date:** 17 December 2026
**Basis:** The Stitch design export for សួនធម្មជាតិ (9 pages and a design system)

---

# Part A: Proposal

## 1. Summary

We propose one online shop for សួនធម្មជាតិ, a plant and flower shop. Customers browse and order on a modern Khmer website. One admin manages products, stock, orders and settings from a private admin panel, and staff can help with orders and stock.

**One shop, one admin, and staff:** this website is only for សួនធម្មជាតិ. Clients visit it to view products, order and track their order. They cannot create a shop, website, admin account or staff account.

**Payment:** cash only. Customers pay when the order is delivered. The website has no online payment, bank transfer, QR code or receipt upload.

## 2. Problem and goals

Small shops often take orders by chat and write them down by hand. Orders, stock and customer history are then hard to track.

| Goal | How the website meets it |
|---|---|
| Customers can order without help | Clear Khmer storefront and guest checkout |
| The admin controls orders in one place | Order list, statuses and cash records |
| Stock stays correct | Stock is held when an order is placed and returned if it is cancelled |
| The shop looks professional | Modern design, large photos and smooth scrolling |
| The system stays simple | One shop, one admin account with staff accounts, and one database |

## 3. Users

| User | What they do |
|---|---|
| **Customer** | Browses, orders, tracks an order and pays cash on delivery. No account needed. |
| **Admin** | One person. Manages products, stock, orders, customers, settings and staff accounts. |
| **Staff** | People who work in the shop. They handle orders, receive cash and change stock. They cannot give refunds, change products or prices, or see the dashboard and settings. |

## 4. Scope

### Version 1

**Storefront**
- Modern design with smooth scrolling and gentle animation
- Homepage, product list with search and category filter, product detail
- Cart and checkout
- Cash on delivery (COD) as the only payment method
- Order confirmation and order tracking
- Mobile layout, including a mobile menu

**Admin panel**
- Login and change password
- Dashboard, orders, products and stock, categories, customers, settings
- Add and edit product form
- Image upload

### Not in version 1
- Any way for clients to create a shop or website
- More than one admin, and public sign-up
- Online payment of any kind, including bank transfer, QR code, card and receipt upload
- Customer accounts and loyalty points
- Discount codes, reviews and delivery driver app
- Deployment: hosting, a live domain and going online are left for later. For now the system runs on a local computer.
- Dark mode (colors exist in the design system, but no page uses them)

### Screens still to be designed
The current export has no design for: login, product list, full cart, add/edit product, order detail, order confirmation or order tracking.

### Changes to the existing screens
The current design includes bank transfer and Telegram, which must be removed:

| Screen | Change |
|---|---|
| Checkout | Remove the bank transfer option and receipt upload. Show "Cash on delivery" as a fixed note. |
| Dashboard and orders | Remove "view receipt" and its pop-up window. Replace the payment column with "cash received". |
| Settings | Remove the bank account, QR code, payment method switches and Telegram link |
| Storefront footer | Remove the Telegram link |

## 5. Technology and design

### 5.1 Technology

The parts marked "decided" are fixed. PostgreSQL is the only database. The rest are recommendations.

| Part | Technology | Purpose |
|---|---|---|
| **Backend (decided)** | Spring Boot, Java 17 or newer | All business rules, security and data access, offered as a REST API |
| **Frontend (decided)** | Next.js with TypeScript | Storefront and admin panel |
| **Styling (decided)** | Tailwind CSS | Colors, fonts and spacing from the existing design system |
| Smooth scrolling | Lenis | Soft, natural scrolling on the storefront |
| Animation | Motion for React | Gentle reveals, hover effects and page transitions |
| **Database (decided)** | PostgreSQL | Reliable storage for products, stock and orders |
| Database access | Spring Data JPA, with Flyway | Reads and saves data, and tracks every database change |
| Admin login | Spring Security | JWT login with two roles: ADMIN and STAFF |
| API description | OpenAPI | Keeps the frontend and backend in agreement |
| **Images (decided)** | `backend/uploads` folder, directly in the Spring Boot server | Spring Boot saves uploaded images here, and PostgreSQL stores their paths |
| New order alerts | Shown inside the admin panel | No outside messaging service |

### 5.2 How the parts work together

```mermaid
flowchart LR
    U[Customer or admin] --> N[Next.js website]
    N -->|REST API| S[Spring Boot]
    S --> D[(PostgreSQL)]
    S --> F[Server folder: backend/uploads]
```

| Job | Next.js | Spring Boot |
|---|:---:|:---:|
| Show pages, animation and the cart | Yes | No |
| Check a form before sending, for quick feedback | Yes | No |
| Check the same data again before saving | No | Yes |
| Calculate prices, delivery fee and totals | Display only | Yes |
| Change stock and order status | No | Yes |
| Check login and permissions | Hide unavailable items | Yes |
| Read or write the database | No | Yes |
| Save and serve uploaded images | No | Yes |

**Main API groups**

| Group | Used by | Examples |
|---|---|---|
| `/api/store/...` | Customers, no login | Shop details, products, checkout, order tracking |
| `/api/admin/...` | The admin, after login | Orders, products, stock, categories, customers, settings |

Storefront pages are prepared on the server, so they open quickly and search engines can read them. When the admin changes a product, its page is refreshed. Price and stock are always checked live at checkout.

### 5.3 Modern look and smooth scrolling

The site keeps the calm, natural style of the current design, with larger photos, more space and gentle movement.

| Area | What the customer sees |
|---|---|
| **Homepage banner** | Large plant photo with the heading appearing softly, and slight depth while scrolling |
| **Header** | Stays at the top, becomes smaller when scrolling down, with a clear cart badge |
| **Scrolling** | Smooth movement with the mouse wheel and when jumping to a section |
| **Sections** | Content fades in and rises slightly, once, as it comes into view |
| **Product cards** | Large photo, soft zoom, and a second photo on hover |
| **Product page** | Photo gallery with swipe and zoom, and an "add to cart" bar that stays visible on phones |
| **Cart** | Slides in from the side without leaving the page |
| **Loading** | Soft placeholder shapes instead of a blank page |
| **Phone** | Slide-out menu, large buttons and one-hand use |

**Rules that keep it fast and comfortable**
- Smooth scrolling is for the storefront only. Admin pages scroll normally, so daily work stays quick.
- Phones keep their own touch scrolling, which is already smooth.
- Customers who turn on "reduce motion" on their device get no smooth scrolling or moving effects.
- Hover effects take about 150 ms and entrances about 250 ms, following the design system. Larger sections may take up to 600 ms.
- Khmer text is animated as whole lines or blocks, never letter by letter, because splitting it breaks the joined characters.
- Checkout has almost no animation, so nothing distracts from completing the order.
- Speed targets on a typical phone: main content within 2.5 seconds, response to a tap within 200 ms, and a layout shift score below 0.1.

The admin can change the logo, colors and banner in settings, without changing code.

The mockups load Tailwind from a CDN and images from Google-hosted links. Both must be replaced before launch: Tailwind with a production build, and images with files in our own `backend/uploads` folder.

### 5.4 Image uploads

Images are saved directly in the Spring Boot server folder, `backend/uploads`. No outside storage service is used. PostgreSQL stores only the path, not the image itself, which keeps the database small and fast.

```
flower-shop/
  backend/              Spring Boot server
    src/
    uploads/
      branding/         logo and homepage banner
      categories/       category photos
      products/         product photos
      admin/            admin profile photo
  frontend/             Next.js
```

**When the admin uploads an image**
1. Next.js sends the file to Spring Boot.
2. Spring Boot checks that the admin is logged in.
3. It accepts only JPG, PNG and WebP files up to 5 MB, and checks the real content, not just the file name.
4. It makes a smaller copy for fast loading, and gives the file a new random name.
5. It saves the file in the matching folder, then saves the path in PostgreSQL, for example `products/8f3c2a.webp`.
6. If saving to the database fails, the new file is removed.

**Rules**
- Spring Boot chooses the folder and file name itself, and never uses the name sent by the browser.
- When an image is replaced, the old file is deleted only after the new path is saved.
- Customers view images through Spring Boot at `/images/...`. They can only view images, not list folders or upload.
- The folder sits beside `src`, not inside it, so new images appear immediately without rebuilding the server.
- The folder location is a setting, so it can be moved later without changing code.
- Uploaded files are not added to Git. The folder must be backed up together with the database, because each needs the other.

### 5.5 New order alerts

New orders appear in the admin panel with a number badge and a short on-screen message. The page checks for new orders every 30 seconds while it is open. If the panel is closed, the admin sees new orders the next time they open it.

## 6. Delivery phases

| Phase | Result | Complete when |
|---|---|---|
| **1. Foundation** | Spring Boot API, Next.js website, database, admin login | The admin can log in, and nobody else can open the admin panel |
| **2. Catalog** | Categories, products, sizes, stock, image upload, and the modern storefront with smooth scrolling | The admin adds a product, it appears in the shop, and the speed targets in section 5.3 are met |
| **3. Ordering** | Cart, checkout, cash records, tracking | A cash order works from checkout to completion |
| **4. Admin panel** | Dashboard, orders, customers, settings, new order alerts | The admin can run daily work without help |
| **5. Testing** | Full testing on a local computer, with sample products | Everything works from product setup to a completed cash order |

Deployment is not part of these phases. It will be planned separately when you are ready.

Dates and cost should be estimated after the decisions in section 18 are made.

---

# Part B: System Logic

## 7. Admin login and access

1. The admin opens the private login page, which is not linked from the storefront.
2. They enter an email and password.
3. Spring Boot checks them and creates a signed JWT, kept in a secure cookie.
4. The JWT ends after 8 hours, and the admin must log in again.

**Rules**
- There is exactly one admin account. It is created when the system is first set up.
- There is no sign-up page, and the API has no way to create another admin. Only the admin can create staff accounts, and can stop them at any time.
- The admin can change their password in settings. This cancels all old JWTs. A forgotten password is reset directly on the server.
- Every admin request is checked by Spring Boot. Without a valid login, it is refused.
- Customers never log in. They can only view the shop, place an order and track their own order.

## 8. Data model

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : groups
    PRODUCT ||--|{ PRODUCT_VARIANT : "sold as"
    PRODUCT ||--o{ PRODUCT_IMAGE : shows
    PRODUCT_VARIANT ||--o{ STOCK_MOVEMENT : records
    PRODUCT_VARIANT ||--o{ ORDER_ITEM : "ordered as"
    CUSTOMER ||--o{ ORDER : places
    DELIVERY_SLOT ||--o{ ORDER : schedules
    ORDER ||--|{ ORDER_ITEM : contains
    ORDER ||--o{ ORDER_HISTORY : logs
    ORDER |o--o{ STOCK_MOVEMENT : causes
    ADMIN_USER
    SHOP_SETTINGS
```

| Record | Important fields |
|---|---|
| **Admin user** | name, email, password (hashed), photo, role, active. One admin, and any number of staff. |
| **Role** | ADMIN or STAFF |
| **Shop settings** | shop name, logo, colors, banner, phone, address, hours, delivery fee, free delivery minimum, social links. One row only. |
| **Category** | name, description, image, active, display order |
| **Product** | name, description, category, care guide, visible, deleted date |
| **Product variant** | size name, price, stock, low-stock level |
| **Product image** | file path, description, display order |
| **Customer** | name, phone, latest address, first order date |
| **Delivery slot** | name, start time, end time, active |
| **Order** | order number, contact and address copy, delivery date and slot, subtotal, delivery fee, total, cash received (amount and time), refund (amount and reason), order status, tracking code |
| **Order item** | product name, size, unit price and quantity, copied at purchase |
| **Stock movement** | variant, change, reason, related order |
| **Order history** | old status, new status, time, note |

**Key choices**
- **Stock belongs to a size, not a product.** Selling a large Monstera must not reduce the number of small ones.
- **Orders copy names and prices.** Later price changes must not alter old orders.
- **Money is stored as whole cents** to avoid rounding errors.
- **Products are hidden, not erased,** because old orders refer to them.

## 9. Catalog rules

- A product appears in the shop only if it is visible, not deleted, in an active category, and has at least one size.
- If sizes have different prices, the product card shows "from" the lowest price. The mockup shows Monstera at $18 on the homepage and $25 on its own page, which would confuse customers.
- A size with zero stock is shown as sold out and cannot be added.
- A size is "low stock" when its stock is above zero and at or below its low-stock level.
- A category that still has products cannot be deleted. The admin must move the products or deactivate the category.

## 10. Cart and checkout

```mermaid
flowchart TD
    A[Add size and quantity to cart] --> B[Open checkout]
    B --> C[Enter name, phone, address, date, slot]
    C --> D[See total to pay in cash on delivery]
    D --> F[Confirm order]
    F --> G{Server checks prices, stock and slot}
    G -->|Problem| H[Explain what changed and return to checkout]
    H --> B
    G -->|Valid| I[Save order and hold stock together]
    I --> J[Show order number and tracking link]
    I --> K[Show new order in admin panel]
```

**When the customer confirms, the server:**
1. Checks name, phone, address, delivery date and slot.
2. Loads current prices from the database and ignores any price sent by the browser.
3. Calculates the totals.
4. In **one database transaction**: reduces stock, finds or creates the customer, and saves the order, its items and its history.
5. The new order then appears in the admin panel.

**Totals**

```
subtotal     = sum of (unit price x quantity)
delivery fee = 0             if free delivery is on and subtotal >= minimum
             = standard fee  otherwise
total        = subtotal + delivery fee
```

Using the mockup's settings ($2.00 fee, free from $30.00):

| Subtotal | Delivery | Total |
|---|---|---|
| $25.00 | $2.00 | $27.00 |
| $30.00 | $0.00 | $30.00 |

**Other rules**
- If a price changed since the item was added, the customer must see and accept the new total.
- Pressing Confirm twice must create only one order. Each checkout carries a unique key to ensure this.
- Delivery slots come only from shop settings. The mockup's checkout and settings pages currently show different times.
- Past dates and slots that have already started are not offered. Times use the Phnom Penh time zone.

## 11. Stock logic

| Event | Effect on stock |
|---|---|
| Order placed | Reduced by the ordered quantity |
| Order cancelled before dispatch | Returned in full |
| Order cancelled after dispatch | The admin chooses whether the items are fit to return |
| Admin restocks or corrects | Changed by the entered amount, with a reason |

Stock is reduced only if enough remains, in a single database step. If two customers buy the last plant at the same moment, one succeeds and the other is told it has sold out. Stock can never go below zero.

Every change creates a stock movement record, so the admin can see why a number changed.

## 12. Order status

Each order has one status. No separate payment status is needed, because an order is completed only when its cash has been received.

```mermaid
stateDiagram-v2
    [*] --> Pending
    Pending --> Preparing
    Preparing --> Delivering
    Delivering --> Completed
    Pending --> Cancelled
    Preparing --> Cancelled
    Delivering --> Cancelled
    Completed --> [*]
    Cancelled --> [*]
```

| Status | Khmer label | Rule |
|---|---|---|
| Pending | រង់ចាំ | New order, not yet confirmed by the shop |
| Preparing | កំពុងរៀបចំ | The admin has confirmed the order with the customer |
| Delivering | កំពុងដឹក | Order has left the shop, cash not yet received |
| Completed | រួចរាល់ | Delivered and cash received |
| Cancelled | បានបោះបង់ | Reason required. **New: not in the current design.** |

Steps cannot be skipped. If the admin corrects a mistake on a finished order, a reason is required and the correction is recorded.

## 13. Cash collection

1. Checkout, the confirmation page and the tracking page all show the exact amount to pay in cash.
2. The delivery person hands over the order and collects the cash.
3. The admin enters the amount received and marks the order Completed. The system records the time.
4. If the amount differs from the total, the admin must enter a reason.
5. If the customer refuses the order or cannot be reached, the admin cancels it with a reason. Stock then follows the rules in section 11.
6. If cash is given back later, the admin records a refund with the amount and reason. The order stays Completed.

At the end of the day, the admin compares the cash in hand with the total recorded for that day.

## 14. Customers and tracking

- Customers are matched by phone number. Numbers are standardized first, so `012 345 678` and `+855 12 345 678` are the same person.
- Each order has a private tracking link with a long random code. An order number alone is not enough, because it is easy to guess.
- A phone number typed at checkout never reveals past orders or saved addresses.
- Order numbers count up one by one, for example `#ORD-1042`.

## 15. Dashboard figures

| Figure | Definition |
|---|---|
| Orders today | Orders created today, excluding cancelled |
| Waiting for review | Orders with Pending status |
| Monthly revenue | Cash received this month, by the date it was received, minus refunds recorded this month |
| Low stock | Number of sizes at or below their low-stock level, including sold out |
| Total customers | Customers with at least one order |
| New customers | Customers whose first order was this month |
| Frequent customers | Customers with 3 or more completed orders |

## 16. Permissions

| Action | Customer | Admin |
|---|:---:|:---:|
| View visible products | Yes | Yes |
| Place an order | Yes | Yes |
| Track an order | Own order, with its private link | All orders |
| Change order status and record cash | No | Yes |
| Manage products, images, stock and categories | No | Yes |
| View customers and revenue | No | Yes |
| Change shop settings | No | Yes |
| Create another admin | No | No |

## 17. Security and reliability

- The admin password is securely hashed, and repeated failed logins are limited.
- Login uses a signed JWT in a secure cookie. Page scripts cannot read it, and other websites cannot use it.
- Spring Boot checks every admin request. Hiding a button is not protection.
- Checkout and tracking are rate-limited against spam.
- Daily backups and a tested restore will be set up with deployment, before any real orders.
- Automated tests must cover admin access, totals, simultaneous purchases of the last item, and status changes.

---

# Part C: Decisions and Risks

## 18. Decisions needed

| # | Question | Recommendation |
|---|---|---|
| 1 | Can customers also pick up and pay at the shop? | Delivery only in version 1 |
| 2 | Is cash accepted in USD only, or also Riel? | Show prices in USD. If Riel is accepted, the admin sets the exchange rate. |
| 3 | Should the admin phone the customer before preparing an order? | Yes, because nothing is paid in advance |
| 4 | Khmer only, or Khmer and English? | Khmer first, with text stored so English can be added |
| 5 | Delivery in Phnom Penh only, or by province? | One flat fee first |
| 6 | Are there many existing product photos to bring in? | Import them once, then use the admin upload |

## 19. Main risks

| Risk | Reduction |
|---|---|
| Someone else gets into the admin panel | Strong password, limited login attempts, and checks on every request |
| Only one admin, who may be away or forget the password | Password reset on the server, and a trusted person who knows how to do it |
| Fake orders, or customers refusing delivery | Rate limits, and a phone call before preparing |
| Cash lost or recorded wrongly | Each payment records the amount and time, and the admin checks the daily total |
| Selling more than is in stock | Stock held in one step when the order is placed |
| Image files are lost, or do not match the database | Back up the `backend/uploads` folder and the database together |
| Animation makes the site slow on cheaper phones | Simple effects only, compressed images, and testing on a real low-cost phone |
| Missing screens delay work | Design the missing screens before their phase starts |

## 20. Next steps

1. Answer the decisions in section 18.
2. Approve the version 1 scope in section 4.
3. Design the missing screens.
4. Estimate time and cost, then begin Phase 1.
