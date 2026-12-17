import { ApiError } from "./client-api";

/** Texts for problems where Spring Boot did not answer. */
const own: Record<string, string> = {
  NETWORK: "មិនអាចភ្ជាប់បានទេ សូមពិនិត្យអ៊ីនធឺណិត ហើយព្យាយាមម្តងទៀត",
  LOGIN_REQUIRED: "សូមចូលគណនីម្តងទៀត",
};

export function messageFor(error: unknown) {
  if (error instanceof ApiError) {
    const text = error.detail ?? own[error.code];
    if (text) return text;
  }
  return "មានបញ្ហាកើតឡើង សូមព្យាយាមម្តងទៀត";
}

/** Some codes belong to one field, so the message is shown under it. */
const fieldOfCode: Record<string, string> = {
  INVALID_PHONE: "phone",
  EMAIL_USED: "email",
  WRONG_PASSWORD: "currentPassword",
  NAME_USED: "name",
  NOTE_REQUIRED: "note",
  REASON_REQUIRED: "reason",
  REFUND_TOO_LARGE: "amountCents",
  INVALID_CATEGORY: "categoryId",
  INVALID_TIME: "endTime",
};

export function fieldErrors(error: unknown): Record<string, string> {
  if (!(error instanceof ApiError)) return {};
  const field = fieldOfCode[error.code];
  return field ? { ...error.fields, [field]: messageFor(error) } : error.fields;
}

export const codeOf = (error: unknown) => (error instanceof ApiError ? error.code : "UNKNOWN");
