import { defineStore } from "pinia";
import type { Company } from "@/models";

interface CompanyState {
  currentCompany: Company | null;
}

export const useCompanyStore = defineStore("company", {
  state: (): CompanyState => ({
    currentCompany: null,
  }),
  actions: {
    setCompany(rawCompany: any) {
      let finalId = rawCompany.id;

      if (!finalId && rawCompany.self) {
        const parts = rawCompany.self.split("/");
        const idStr = parts[parts.length - 1] || parts[parts.length - 2];
        finalId = parseInt(idStr);
      }

      const cleanCompany: Company = {
        ...rawCompany,
        id: finalId,
      };

      this.currentCompany = cleanCompany;
    },

    clearCompany() {
      this.currentCompany = null;
    },
  },
});
