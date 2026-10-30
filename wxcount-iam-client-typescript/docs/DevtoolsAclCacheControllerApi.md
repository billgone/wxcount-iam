# DevtoolsAclCacheControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**evictCache**](DevtoolsAclCacheControllerApi.md#evictcache) | **POST** /devtools/acl/cache/evict |  |

## evictCache

> EvictAclCacheResponse evictCache(evictAclCacheRequest)

### Example

```ts
import {
  Configuration,
  DevtoolsAclCacheControllerApi,
} from '@wxcount/iam-client';
import type { EvictCacheRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new DevtoolsAclCacheControllerApi();

  const body = {
    // EvictAclCacheRequest
    evictAclCacheRequest: ...,
  } satisfies EvictCacheRequest;

  try {
    const data = await api.evictCache(body);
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
| **evictAclCacheRequest** | [EvictAclCacheRequest](EvictAclCacheRequest.md) |  | |

### Return type

[**EvictAclCacheResponse**](EvictAclCacheResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
