import { useEffect, useState } from "react";
import {
  askQuestion,
  getUploadConfig,
  uploadDocument,
} from "./api/documentApi";
import "./index.css";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

function App() {
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploadedDocument, setUploadedDocument] = useState(null);

  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");

  const [uploadLoading, setUploadLoading] = useState(false);
  const [questionLoading, setQuestionLoading] = useState(false);

  const [uploadError, setUploadError] = useState("");
  const [questionError, setQuestionError] = useState("");

  const [uploadConfig, setUploadConfig] = useState(null);

  useEffect(() => {
    getUploadConfig()
      .then((config) => setUploadConfig(config))
      .catch(() => {
        setUploadConfig({
          maxFileSizeMb: 100,
          allowedExtensions: [".pdf", ".docx"],
        });
      });
  }, []);

  const handleFileChange = (event) => {
    setSelectedFile(event.target.files[0]);
    setUploadError("");
  };

  const getErrorMessage = (err) => {
    if (err.response?.data?.message) {
      return err.response.data.message;
    }

    if (err.response?.status === 413) {
      return "File size should not be more than 100MB";
    }

    if (
      err.code === "ERR_NETWORK" ||
      err.code === "ERR_CONNECTION_ABORTED" ||
      err.message?.includes("Network Error")
    ) {
      return "File size should not be more than 100MB";
    }

    return "Something went wrong";
  };

  const validateFileBeforeUpload = () => {
    if (!selectedFile) {
      return "Please select a PDF or Word document";
    }

    if (!uploadConfig) {
      return "";
    }

    const maxFileSizeMb = uploadConfig.maxFileSizeMb || 100;
    const maxFileSizeInBytes = maxFileSizeMb * 1024 * 1024;

    if (selectedFile.size > maxFileSizeInBytes) {
      return `File size should not be more than ${maxFileSizeMb}MB`;
    }

    const allowedExtensions = uploadConfig.allowedExtensions ||
      uploadConfig.allowedTypes || [".pdf", ".docx"];

    const fileName = selectedFile.name.toLowerCase();

    const isAllowedFile = allowedExtensions.some((extension) =>
      fileName.endsWith(extension.toLowerCase()),
    );

    if (!isAllowedFile) {
      return "Upload only valid file format";
    }

    return "";
  };

  const handleUpload = async () => {
    const validationMessage = validateFileBeforeUpload();

    if (validationMessage) {
      setUploadError(validationMessage);
      return;
    }

    try {
      setUploadLoading(true);

      setUploadError("");
      setQuestionError("");
      setQuestion("");
      setAnswer("");
      setUploadedDocument(null);

      const response = await uploadDocument(selectedFile);

      setUploadedDocument(response);

      toast.success(
        `Document uploaded successfully\nFile: ${response.fileName}`,
      );
    } catch (err) {
      setUploadError(getErrorMessage(err));
      setUploadedDocument(null);
    } finally {
      setUploadLoading(false);
    }
  };

  const handleAskQuestion = async () => {
    if (!uploadedDocument?.documentId) {
      setQuestionError("Please upload a document first");
      return;
    }

    if (!question.trim()) {
      setQuestionError("Question is required");
      return;
    }

    try {
      setQuestionLoading(true);

      setQuestionError("");
      setUploadError("");
      setAnswer("");

      const response = await askQuestion(uploadedDocument.documentId, question);

      setAnswer(response.answer);
    } catch (err) {
      setQuestionError(getErrorMessage(err));
    } finally {
      setQuestionLoading(false);
    }
  };

  return (
    <div className="app">
      <div className="container">
        <h1>TalktoAnyDoc</h1>

        <p className="subtitle">
          Upload a PDF or Word document and ask questions from its content.
        </p>

        <div className="card">
          <h2>Upload Document</h2>

          <input
            type="file"
            accept=".pdf,.docx"
            onChange={handleFileChange}
            disabled={uploadLoading}
          />

          <div className="button-group">
            <button onClick={handleUpload} disabled={uploadLoading} id="upload">
              {uploadLoading ? "Uploading..." : "Upload"}
            </button>
          </div>

          {uploadError && <p className="error">{uploadError}</p>}
        </div>

        {uploadedDocument && (
          <div className="card">
            <h2>Ask Question</h2>

            <textarea
              placeholder="Example: What are the eligibility criteria?"
              value={question}
              onChange={(e) => {
                setQuestion(e.target.value);
                setQuestionError("");
              }}
            />

            <button onClick={handleAskQuestion} disabled={questionLoading}>
              {questionLoading ? "Generating Answer..." : "Ask"}
            </button>

            {questionError && <p className="error">{questionError}</p>}

            {answer && (
              <div className="answer-box">
                <h3>Answer</h3>

                {answer.split("\n").map((line, index) =>
                  line.trim() ? (
                    <p
                      key={index}
                      style={{
                        marginBottom: "12px",
                        whiteSpace: "pre-line",
                      }}
                    >
                      {line}
                    </p>
                  ) : null,
                )}
              </div>
            )}
          </div>
        )}
      </div>

      <ToastContainer
        position="top-right"
        autoClose={3000}
        hideProgressBar={false}
      />
    </div>
  );
}

export default App;
