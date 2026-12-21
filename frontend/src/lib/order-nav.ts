// Remembers, in this tab only, that an order was opened from the ការកុម្ម៉ង់ list.
// It lives in memory: a new tab or a reload starts without it, so "back" never leaves the website.
let openedFromList = false;

export const markOpenedFromList = () => {
  openedFromList = true;
};

/** True once: the next "back" may use the browser history to return to the list with its results. */
export function takeOpenedFromList() {
  const value = openedFromList;
  openedFromList = false;
  return value;
}
