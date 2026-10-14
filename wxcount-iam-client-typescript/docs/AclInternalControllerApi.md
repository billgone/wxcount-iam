# AclInternalControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**aclInternalCascadeRestore**](AclInternalControllerApi.md#aclinternalcascaderestore) | **POST** /api/acl/internal/cascade/restore |  |
| [**aclInternalCascadeSoftDelete**](AclInternalControllerApi.md#aclinternalcascadesoftdelete) | **POST** /api/acl/internal/cascade/soft-delete |  |
| [**aclInternalInvalidateCategoryAclViewChanged**](AclInternalControllerApi.md#aclinternalinvalidatecategoryaclviewchanged) | **POST** /api/acl/internal/invalidate/category-acl-view-changed |  |
| [**aclInternalInvalidateInstanceChainChanged**](AclInternalControllerApi.md#aclinternalinvalidateinstancechainchanged) | **POST** /api/acl/internal/invalidate/resource-instance-chain-changed |  |
| [**aclInternalInvalidateOwnerChainChanged**](AclInternalControllerApi.md#aclinternalinvalidateownerchainchanged) | **POST** /api/acl/internal/invalidate/resource-owner-chain-changed |  |
| [**aclInternalInvalidateResourceDeleted**](AclInternalControllerApi.md#aclinternalinvalidateresourcedeleted) | **POST** /api/acl/internal/invalidate/resource-deleted |  |
| [**aclInternalInvalidateResourceRestored**](AclInternalControllerApi.md#aclinternalinvalidateresourcerestored) | **POST** /api/acl/internal/invalidate/resource-restored |  |
| [**aclInternalSysAdminResolve**](AclInternalControllerApi.md#aclinternalsysadminresolve) | **GET** /api/acl/internal/sys-admin |  |

## aclInternalCascadeRestore

> AclCascadeResponse aclInternalCascadeRestore(aclInternalResourceRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalCascadeRestoreRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInternalResourceRequest
    aclInternalResourceRequest: ...,
  } satisfies AclInternalCascadeRestoreRequest;

  try {
    const data = await api.aclInternalCascadeRestore(body);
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
| **aclInternalResourceRequest** | [AclInternalResourceRequest](AclInternalResourceRequest.md) |  | |

### Return type

[**AclCascadeResponse**](AclCascadeResponse.md)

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

## aclInternalCascadeSoftDelete

> AclCascadeResponse aclInternalCascadeSoftDelete(aclInternalResourceRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalCascadeSoftDeleteRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInternalResourceRequest
    aclInternalResourceRequest: ...,
  } satisfies AclInternalCascadeSoftDeleteRequest;

  try {
    const data = await api.aclInternalCascadeSoftDelete(body);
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
| **aclInternalResourceRequest** | [AclInternalResourceRequest](AclInternalResourceRequest.md) |  | |

### Return type

[**AclCascadeResponse**](AclCascadeResponse.md)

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

## aclInternalInvalidateCategoryAclViewChanged

> aclInternalInvalidateCategoryAclViewChanged(aclInvalidateViewRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalInvalidateCategoryAclViewChangedRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInvalidateViewRequest
    aclInvalidateViewRequest: ...,
  } satisfies AclInternalInvalidateCategoryAclViewChangedRequest;

  try {
    const data = await api.aclInternalInvalidateCategoryAclViewChanged(body);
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
| **aclInvalidateViewRequest** | [AclInvalidateViewRequest](AclInvalidateViewRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclInternalInvalidateInstanceChainChanged

> aclInternalInvalidateInstanceChainChanged(aclInvalidateInstanceChainRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalInvalidateInstanceChainChangedRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInvalidateInstanceChainRequest
    aclInvalidateInstanceChainRequest: ...,
  } satisfies AclInternalInvalidateInstanceChainChangedRequest;

  try {
    const data = await api.aclInternalInvalidateInstanceChainChanged(body);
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
| **aclInvalidateInstanceChainRequest** | [AclInvalidateInstanceChainRequest](AclInvalidateInstanceChainRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclInternalInvalidateOwnerChainChanged

> aclInternalInvalidateOwnerChainChanged(aclInvalidateOwnerChainRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalInvalidateOwnerChainChangedRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInvalidateOwnerChainRequest
    aclInvalidateOwnerChainRequest: ...,
  } satisfies AclInternalInvalidateOwnerChainChangedRequest;

  try {
    const data = await api.aclInternalInvalidateOwnerChainChanged(body);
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
| **aclInvalidateOwnerChainRequest** | [AclInvalidateOwnerChainRequest](AclInvalidateOwnerChainRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclInternalInvalidateResourceDeleted

> aclInternalInvalidateResourceDeleted(aclInternalResourceRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalInvalidateResourceDeletedRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInternalResourceRequest
    aclInternalResourceRequest: ...,
  } satisfies AclInternalInvalidateResourceDeletedRequest;

  try {
    const data = await api.aclInternalInvalidateResourceDeleted(body);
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
| **aclInternalResourceRequest** | [AclInternalResourceRequest](AclInternalResourceRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclInternalInvalidateResourceRestored

> aclInternalInvalidateResourceRestored(aclInternalResourceRequest)

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalInvalidateResourceRestoredRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  const body = {
    // AclInternalResourceRequest
    aclInternalResourceRequest: ...,
  } satisfies AclInternalInvalidateResourceRestoredRequest;

  try {
    const data = await api.aclInternalInvalidateResourceRestored(body);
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
| **aclInternalResourceRequest** | [AclInternalResourceRequest](AclInternalResourceRequest.md) |  | |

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
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclInternalSysAdminResolve

> SysAdminResolveResponse aclInternalSysAdminResolve()

### Example

```ts
import {
  Configuration,
  AclInternalControllerApi,
} from '@wxcount/iam-client';
import type { AclInternalSysAdminResolveRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclInternalControllerApi();

  try {
    const data = await api.aclInternalSysAdminResolve();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**SysAdminResolveResponse**](SysAdminResolveResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `*/*`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
