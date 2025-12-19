export interface Document {
  id: number;
  name: string;
  fileType: string;

  selfUri: string;
  companyUri?: string;
  productUri?: string;
  requestUri?: string;
}
