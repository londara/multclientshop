// Money is always in cents. Dates are "2026-12-31", delivery times "08:00:00", and moments ISO text in UTC.
export type OrderStatus = "pending" | "preparing" | "delivering" | "completed" | "cancelled";
export type Role = "ADMIN" | "STAFF";

export type Page<T> = { items: T[]; page: number; size: number; totalItems: number; totalPages: number };
export type Audit = { createdAt: string; createdBy: string | null; updatedAt: string; updatedBy: string | null };
export type ImageSaved = { imageUrl: string };

// ---------- Shop ----------
export type Shop = {
  shopName: string; logoUrl: string | null; themePrimary: string | null; themeAccent: string | null;
  heroTitle: string | null; heroText: string | null; heroImageUrl: string | null;
  phone: string | null; email: string | null; address: string | null; openingHours: string | null;
  deliveryFeeCents: number; freeDeliveryOn: boolean; freeDeliveryMinCents: number;
  facebookUrl: string | null; tiktokUrl: string | null; instagramUrl: string | null;
};
export type Category = { id: number; name: string; imageUrl: string | null; productCount: number };
export type ProductCard = {
  id: number; name: string; unitLabel: string | null; imageUrl: string | null;
  priceCents: number; priceFrom: boolean; soldOut: boolean;
};
export type Photo = { imageUrl: string; smallImageUrl: string; altText: string | null };
export type ShopSize = { variantId: number; sizeName: string; priceCents: number; soldOut: boolean };
export type ProductDetail = {
  id: number; categoryId: number; categoryName: string; name: string; description: string | null;
  shopName: string | null; shopPhone: string | null;
  unitLabel: string | null; careLight: string | null; careWater: string | null; carePlacement: string | null;
  images: Photo[]; variants: ShopSize[];
};
export type DeliveryTime = { id: number; name: string; startTime: string; endTime: string };

// ---------- Cart and orders ----------
export type CartLine = {
  variantId: number; productId: number | null; name: string | null; size: string | null;
  imageUrl: string | null; unitPriceCents: number; quantity: number; available: boolean;
};
export type CartResult = { items: CartLine[]; subtotalCents: number; deliveryFeeCents: number; totalCents: number };
export type OrderPlaced = { orderNumber: number; trackingCode: string; totalCents: number };
export type OrderItem = { name: string; size: string; unitPriceCents: number; quantity: number; lineTotalCents: number };
export type Tracking = {
  orderNumber: number; status: OrderStatus; deliveryDate: string; deliveryTime: string; items: OrderItem[];
  subtotalCents: number; deliveryFeeCents: number; totalCents: number; createdAt: string;
};
/** One order in the history of a phone. */
export type CustomerOrder = {
  orderNumber: number; trackingCode: string; status: OrderStatus; deliveryDate: string; deliveryTime: string;
  items: OrderItem[]; totalCents: number; createdAt: string;
};

// ---------- Admin ----------
export type Login = { token: string; tokenType: string; expiresInSeconds: number; role: Role };
export type Me = { fullName: string; email: string; avatarUrl: string | null; role: Role };
export type Staff = {
  id: number; fullName: string; email: string; role: Role; active: boolean; lastLoginAt: string | null; audit: Audit;
};
export type OrderRow = {
  id: number; orderNumber: number; contactName: string; contactPhone: string; totalCents: number;
  status: OrderStatus; cashReceivedCents: number | null; refundCents: number | null;
  deliveryDate: string; deliveryTime: string; createdAt: string;
};
export type OrderList = { orders: Page<OrderRow>; statusCounts: Record<OrderStatus, number> };
export type PendingCount = { pending: number; newestOrderId: number };
export type Dashboard = {
  ordersToday: number; waiting: number; revenueThisMonthCents: number; lowStockCount: number; latestOrders: OrderRow[];
};
/** An order line on the admin pages: it also has the shop (empty for very old orders). */
export type AdminOrderItem = OrderItem & { shopName: string | null };
export type OrderEvent = { from: OrderStatus | null; to: OrderStatus; note: string | null; at: string; by: string | null };
export type OrderDetail = {
  id: number; orderNumber: number; trackingCode: string; status: OrderStatus; customerId: number;
  contactName: string; contactPhone: string; deliveryAddress: string; deliveryDate: string; deliveryTime: string;
  items: AdminOrderItem[]; subtotalCents: number; deliveryFeeCents: number; totalCents: number;
  cancelReason: string | null; cashReceivedCents: number | null; cashReceivedAt: string | null; cashNote: string | null;
  refundCents: number | null; refundReason: string | null; refundedAt: string | null;
  createdAt: string; history: OrderEvent[]; audit: Audit;
};
export type ProductRow = {
  id: number; name: string; shopName: string | null; categoryName: string; imageUrl: string | null; minPriceCents: number;
  maxPriceCents: number; totalStock: number; lowStock: boolean; visible: boolean;
};
export type AdminSize = { id: number; sizeName: string; priceCents: number; stockQty: number; lowStockLevel: number };
export type AdminPhoto = { id: number; imageUrl: string; smallImageUrl: string; altText: string | null };
export type AdminProduct = {
  id: number; categoryId: number; name: string; shopName: string | null; shopPhone: string | null;
  description: string | null; unitLabel: string | null;
  careLight: string | null; careWater: string | null; carePlacement: string | null; visible: boolean;
  variants: AdminSize[]; images: AdminPhoto[]; audit: Audit;
};
export type Stock = { variantId: number; stockQty: number };
export type StockMovement = {
  id: number; changeQty: number; reason: "order" | "cancel" | "restock" | "correction"; note: string | null;
  orderNumber: number | null; createdAt: string; createdBy: string | null;
};
export type AdminCategory = {
  id: number; name: string; description: string | null; imageUrl: string | null;
  active: boolean; sortOrder: number; productCount: number; audit: Audit;
};
export type CustomerRow = {
  id: number; fullName: string; phone: string; latestAddress: string | null; orderCount: number;
  totalSpentCents: number; frequent: boolean; createdAt: string;
};
export type CustomerList = {
  customers: Page<CustomerRow>; totalCustomers: number; newThisMonth: number; frequentCustomers: number;
};
export type CustomerDetail = {
  id: number; fullName: string; phone: string; latestAddress: string | null;
  createdAt: string; updatedAt: string; orders: OrderRow[];
};
export type Settings = { shop: Shop; audit: Audit };
export type AdminDeliveryTime = {
  id: number; name: string; startTime: string; endTime: string; active: boolean; sortOrder: number; audit: Audit;
};
