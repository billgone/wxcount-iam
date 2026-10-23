# DeprovisionReportControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**report**](DeprovisionReportControllerApi.md#report) | **POST** /internal/deprovision/{requestId}/report |  |

## report

> report(requestId, deprovisionReportRequest)

### Example

```ts
import {
  Configuration,
  DeprovisionReportControllerApi,
} from '@wxcount/iam-client';
import type { ReportRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DeprovisionReportControllerApi();

  const body = {
    // number
    requestId: 789,
    // DeprovisionReportRequest
    deprovisionReportRequest: ...,
  } satisfies ReportRequest;

  try {
    const data = await api.report(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **requestId** | `number` |  | [Defaults to `undefined`] |
| **deprovisionReportRequest** | [DeprovisionReportRequest](DeprovisionReportRequest.md) |  | |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
