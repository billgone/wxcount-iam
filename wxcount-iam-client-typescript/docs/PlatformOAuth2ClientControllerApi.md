# PlatformOAuth2ClientControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**upsertOAuth2Client**](PlatformOAuth2ClientControllerApi.md#upsertoauth2clientoperation) | **POST** /api/platform/oauth2-clients | 建/更新机器流 OAuth2 client（仅 SUPER_ADMIN；201&#x3D;新建，200&#x3D;更新） |

## upsertOAuth2Client

> OAuth2ClientResponse upsertOAuth2Client(upsertOAuth2ClientRequest)

建/更新机器流 OAuth2 client（仅 SUPER_ADMIN；201&#x3D;新建，200&#x3D;更新）

### Example

```ts
import {
  Configuration,
  PlatformOAuth2ClientControllerApi,
} from '@wxcount/iam-client';
import type { UpsertOAuth2ClientOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new PlatformOAuth2ClientControllerApi();

  const body = {
    // UpsertOAuth2ClientRequest
    upsertOAuth2ClientRequest: ...,
  } satisfies UpsertOAuth2ClientOperationRequest;

  try {
    const data = await api.upsertOAuth2Client(body);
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
| **upsertOAuth2ClientRequest** | [UpsertOAuth2ClientRequest](UpsertOAuth2ClientRequest.md) |  | |

### Return type

[**OAuth2ClientResponse**](OAuth2ClientResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | 更新（clientId 已存在，换 secret/配置） |  -  |
| **201** | 新建（clientId 此前不存在） |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
