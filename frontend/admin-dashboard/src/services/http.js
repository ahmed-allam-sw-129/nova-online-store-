(function () {
  const cfg = window.APP_CONFIG;

  function getAuthToken() {
    return (
        localStorage.getItem("nova_admin_token") ||
        localStorage.getItem("token") ||
        ""
    );
  }

  async function request(endpoint, options = {}) {
    const baseUrl =
        options.baseUrl ||
        (options.useAdminPrefix ? cfg.ADMIN_API_BASE_URL : cfg.API_BASE_URL);

    const cleanEndpoint = String(endpoint || "").startsWith("/")
        ? String(endpoint)
        : `/${String(endpoint || "")}`;
    const url = `${baseUrl}${cleanEndpoint}`;
    const token = getAuthToken();

    const headers = {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    };

    const controller = new AbortController();
    const timeoutId = setTimeout(
        () => controller.abort(),
        options.timeoutMs || cfg.REQUEST_TIMEOUT_MS
    );

    try {
      const response = await fetch(url, {
        method: options.method || "GET",
        headers,
        body: options.body ? JSON.stringify(options.body) : undefined,
        signal: controller.signal,
      });

      clearTimeout(timeoutId);

      const contentType = response.headers.get("content-type") || "";
      const data = contentType.includes("application/json")
          ? await response.json().catch(() => null)
          : await response.text().catch(() => null);

      if (!response.ok) {
        const message =
            (data && data.message) ||
            `HTTP ${response.status}: Request to ${url} failed`;
        const error = new Error(message);
        error.status = response.status;
        error.data = data;
        throw error;
      }

      return data;
    } catch (error) {
      clearTimeout(timeoutId);
      if (error.name === "AbortError") {
        throw new Error(`Request timeout while connecting to ${url}`);
      }
      if (error instanceof TypeError) {
        throw new Error(
            `Cannot reach backend at ${url}. Make sure Spring Boot is running and CORS allows http://localhost:63342.`
        );
      }
      throw error;
    }
  }

  function crud(resource, customBaseUrl) {
    const cleanResource = String(resource || "").replace(/^\/+|\/+$/g, "");
    const targetBaseUrl =
        typeof customBaseUrl === "string" && customBaseUrl.trim().length > 0
            ? customBaseUrl.trim().replace(/\/+$/, "")
            : cfg.API_BASE_URL;
    const opts = { baseUrl: targetBaseUrl };

    return {
      list: (params = {}) => {
        const cleanParams = Object.fromEntries(
            Object.entries(params || {}).filter(([, v]) => v != null && v !== "")
        );
        const qs = new URLSearchParams(cleanParams).toString();
        return request(`/${cleanResource}${qs ? `?${qs}` : ""}`, {
          ...opts,
          method: "GET",
        });
      },
      get: (id) =>
          request(`/${cleanResource}/${id}`, { ...opts, method: "GET" }),
      create: (payload) =>
          request(`/${cleanResource}`, { ...opts, method: "POST", body: payload }),
      update: (id, payload) =>
          request(`/${cleanResource}/${id}`, {
            ...opts,
            method: "PUT",
            body: payload,
          }),
      patch: (id, payload) =>
          request(`/${cleanResource}/${id}`, {
            ...opts,
            method: "PATCH",
            body: payload,
          }),
      remove: (id) =>
          request(`/${cleanResource}/${id}`, { ...opts, method: "DELETE" }),
      delete: (id) =>
          request(`/${cleanResource}/${id}`, { ...opts, method: "DELETE" }),
    };
  }

  const client = {
    connected: true,
    request,
    api: request,
    crud,
    get: (endpoint, options = {}) =>
        request(endpoint, { ...options, method: "GET" }),
    post: (endpoint, body, options = {}) =>
        request(endpoint, { ...options, method: "POST", body }),
    put: (endpoint, body, options = {}) =>
        request(endpoint, { ...options, method: "PUT", body }),
    patch: (endpoint, body, options = {}) =>
        request(endpoint, { ...options, method: "PATCH", body }),
    delete: (endpoint, options = {}) =>
        request(endpoint, { ...options, method: "DELETE" }),
  };

  window.Http = client;
  window.http = client;
})();
