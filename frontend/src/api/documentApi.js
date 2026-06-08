import apiClient from "./apiClient";

export const uploadDocument = async (file) => {
  const formData = new FormData();
  formData.append("file", file);

  try {
    const response = await apiClient.post("/api/documents/upload", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });
    return response.data;
  } catch (error) {
    // Throw error with proper backend message
    throw error;
  }
};

export const askQuestion = async (documentId, question) => {
  try {
    const response = await apiClient.post("/api/questions", {
      documentId,
      question,
    });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const getUploadConfig = async () => {
  const response = await apiClient.get("/api/documents/upload-config");
  return response.data;
};
