import { afterEach, vi } from "vitest";
import { cleanup } from "@testing-library/vue";

afterEach(() => {
  cleanup();
});

if (!("matchMedia" in window)) {
  Object.defineProperty(window, "matchMedia", {
    writable: true,
    value: (query: string) => ({
      media: query,
      matches: false,
      onchange: null,
      addListener: vi.fn(),
      removeListener: vi.fn(),
      addEventListener: vi.fn(),
      removeEventListener: vi.fn(),
      dispatchEvent: vi.fn(),
    }),
  });
}

class ResizeObserverStub implements ResizeObserver {
  observe = vi.fn();
  unobserve = vi.fn();
  disconnect = vi.fn();
}

if (!("ResizeObserver" in window)) {
  // @ts-expect-error allow installing stub globally for tests
  window.ResizeObserver = ResizeObserverStub;
}

// Stub Vuetify CSS imports to avoid Vite CSS handling in unit tests
const vuetifyCssModules = ["VBtn", "VCard", "VCardText", "VCardTitle", "VRow", "VCol", "VChip", "VIcon", "VImg", "VRating", "VProgressLinear", "VDivider"];
vuetifyCssModules.forEach((name) => {
  vi.mock(`vuetify/lib/components/${name}/${name}.css`, () => ({}), { virtual: true });
});
