import type { OrderStatus } from "./types";

export const STATUSES: OrderStatus[] = ["pending", "preparing", "delivering", "completed", "cancelled"];

export const STATUS_TEXT: Record<OrderStatus, string> = {
  pending: "រង់ចាំ",
  preparing: "កំពុងរៀបចំ",
  delivering: "កំពុងដឹក",
  completed: "រួចរាល់",
  cancelled: "បានបោះបង់",
};

export const STATUS_COLOR: Record<OrderStatus, string> = {
  pending: "bg-peach text-peach-ink",
  preparing: "bg-[#e2d6c6] text-ink",
  delivering: "bg-mist text-forest",
  completed: "bg-leaf text-forest",
  cancelled: "bg-danger-soft text-danger-ink",
};
