# AclResolveControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**aclResolveBatchCheck**](AclResolveControllerApi.md#aclresolvebatchcheck) | **POST** /api/acl/resolve-batch |  |
| [**aclResolveCheck**](AclResolveControllerApi.md#aclresolvecheck) | **POST** /api/acl/resolve |  |
| [**aclResolveViews**](AclResolveControllerApi.md#aclresolveviews) | **POST** /api/acl/resolve-views |  |
| [**aclResolveVisibleCategories**](AclResolveControllerApi.md#aclresolvevisiblecategories) | **POST** /api/acl/visible-categories |  |

## aclResolveBatchCheck

> Array&lt;ResolveResponse&gt; aclResolveBatchCheck(resolveBatchRequest)

### Example

```ts
import {
  Configuration,
  AclResolveControllerApi,
} from '@wxcount/iam-client';
import type { AclResolveBatchCheckRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclResolveControllerApi();

  const body = {
    // ResolveBatchRequest
    resolveBatchRequest: ...,
  } satisfies AclResolveBatchCheckRequest;

  try {
    const data = await api.aclResolveBatchCheck(body);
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
| **resolveBatchRequest** | [ResolveBatchRequest](ResolveBatchRequest.md) |  | |

### Return type

[**Array&lt;ResolveResponse&gt;**](ResolveResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclResolveCheck

> ResolveResponse aclResolveCheck(resolveRequest)

### Example

```ts
import {
  Configuration,
  AclResolveControllerApi,
} from '@wxcount/iam-client';
import type { AclResolveCheckRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclResolveControllerApi();

  const body = {
    // ResolveRequest
    resolveRequest: ...,
  } satisfies AclResolveCheckRequest;

  try {
    const data = await api.aclResolveCheck(body);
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
| **resolveRequest** | [ResolveRequest](ResolveRequest.md) |  | |

### Return type

[**ResolveResponse**](ResolveResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclResolveViews

> ResolveViewsResponse aclResolveViews(resolveViewsRequest)

### Example

```ts
import {
  Configuration,
  AclResolveControllerApi,
} from '@wxcount/iam-client';
import type { AclResolveViewsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclResolveControllerApi();

  const body = {
    // ResolveViewsRequest
    resolveViewsRequest: ...,
  } satisfies AclResolveViewsRequest;

  try {
    const data = await api.aclResolveViews(body);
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
| **resolveViewsRequest** | [ResolveViewsRequest](ResolveViewsRequest.md) |  | |

### Return type

[**ResolveViewsResponse**](ResolveViewsResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclResolveVisibleCategories

> VisibleCategoriesResponse aclResolveVisibleCategories(visibleCategoriesRequest)

### Example

```ts
import {
  Configuration,
  AclResolveControllerApi,
} from '@wxcount/iam-client';
import type { AclResolveVisibleCategoriesRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclResolveControllerApi();

  const body = {
    // VisibleCategoriesRequest
    visibleCategoriesRequest: ...,
  } satisfies AclResolveVisibleCategoriesRequest;

  try {
    const data = await api.aclResolveVisibleCategories(body);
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
| **visibleCategoriesRequest** | [VisibleCategoriesRequest](VisibleCategoriesRequest.md) |  | |

### Return type

[**VisibleCategoriesResponse**](VisibleCategoriesResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
