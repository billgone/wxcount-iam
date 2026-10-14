# AclControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**aclBatch**](AclControllerApi.md#aclbatchoperation) | **POST** /api/acl/batch |  |
| [**aclClear**](AclControllerApi.md#aclclear) | **DELETE** /api/acl/clear |  |
| [**aclCreateRole**](AclControllerApi.md#aclcreaterole) | **POST** /api/iam/roles |  |
| [**aclDeleteRole**](AclControllerApi.md#acldeleterole) | **DELETE** /api/iam/roles/{id} |  |
| [**aclDeny**](AclControllerApi.md#acldenyoperation) | **POST** /api/acl/deny |  |
| [**aclGrant**](AclControllerApi.md#aclgrantoperation) | **POST** /api/acl/grant |  |
| [**aclListEntries**](AclControllerApi.md#acllistentries) | **GET** /api/acl |  |
| [**aclListRoles**](AclControllerApi.md#acllistroles) | **GET** /api/iam/roles |  |
| [**aclResolve**](AclControllerApi.md#aclresolve) | **GET** /api/acl/resolve |  |
| [**aclUpdateRolePermissions**](AclControllerApi.md#aclupdaterolepermissions) | **PUT** /api/iam/roles/{id}/permissions |  |

## aclBatch

> aclBatch(aclBatchRequest)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclBatchOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // AclBatchRequest
    aclBatchRequest: ...,
  } satisfies AclBatchOperationRequest;

  try {
    const data = await api.aclBatch(body);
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
| **aclBatchRequest** | [AclBatchRequest](AclBatchRequest.md) |  | |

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

## aclClear

> aclClear(scopeResourceType, scopeResourceId, resourceType, resourceId, subjectType, subjectId)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclClearRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // string
    scopeResourceType: scopeResourceType_example,
    // string
    scopeResourceId: scopeResourceId_example,
    // 'IAM_USER' | 'IAM_TEAM' | 'IAM_POSITION' | 'IAM_ROLE' | 'KB_CATEGORY' | 'SYS_CONFIG' | 'OAUTH2_CLIENT'
    resourceType: resourceType_example,
    // string
    resourceId: resourceId_example,
    // 'USER' | 'TEAM' | 'CLIENT'
    subjectType: subjectType_example,
    // string
    subjectId: subjectId_example,
  } satisfies AclClearRequest;

  try {
    const data = await api.aclClear(body);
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
| **scopeResourceType** | `string` |  | [Defaults to `undefined`] |
| **scopeResourceId** | `string` |  | [Defaults to `undefined`] |
| **resourceType** | `IAM_USER`, `IAM_TEAM`, `IAM_POSITION`, `IAM_ROLE`, `KB_CATEGORY`, `SYS_CONFIG`, `OAUTH2_CLIENT` |  | [Defaults to `undefined`] [Enum: IAM_USER, IAM_TEAM, IAM_POSITION, IAM_ROLE, KB_CATEGORY, SYS_CONFIG, OAUTH2_CLIENT] |
| **resourceId** | `string` |  | [Defaults to `undefined`] |
| **subjectType** | `USER`, `TEAM`, `CLIENT` |  | [Defaults to `undefined`] [Enum: USER, TEAM, CLIENT] |
| **subjectId** | `string` |  | [Defaults to `undefined`] |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclCreateRole

> RoleResponse aclCreateRole(roleCreateRequest)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclCreateRoleRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // RoleCreateRequest
    roleCreateRequest: ...,
  } satisfies AclCreateRoleRequest;

  try {
    const data = await api.aclCreateRole(body);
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
| **roleCreateRequest** | [RoleCreateRequest](RoleCreateRequest.md) |  | |

### Return type

[**RoleResponse**](RoleResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclDeleteRole

> aclDeleteRole(id)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclDeleteRoleRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // string
    id: id_example,
  } satisfies AclDeleteRoleRequest;

  try {
    const data = await api.aclDeleteRole(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |

### Return type

`void` (Empty response body)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: Not defined

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | No Content |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclDeny

> aclDeny(aclDenyRequest)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclDenyOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // AclDenyRequest
    aclDenyRequest: ...,
  } satisfies AclDenyOperationRequest;

  try {
    const data = await api.aclDeny(body);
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
| **aclDenyRequest** | [AclDenyRequest](AclDenyRequest.md) |  | |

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

## aclGrant

> aclGrant(aclGrantRequest)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclGrantOperationRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // AclGrantRequest
    aclGrantRequest: ...,
  } satisfies AclGrantOperationRequest;

  try {
    const data = await api.aclGrant(body);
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
| **aclGrantRequest** | [AclGrantRequest](AclGrantRequest.md) |  | |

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

## aclListEntries

> Array&lt;AclEntryResponse&gt; aclListEntries(resourceType, resourceId, scopeResourceType, scopeResourceId)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclListEntriesRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // 'IAM_USER' | 'IAM_TEAM' | 'IAM_POSITION' | 'IAM_ROLE' | 'KB_CATEGORY' | 'SYS_CONFIG' | 'OAUTH2_CLIENT'
    resourceType: resourceType_example,
    // string
    resourceId: resourceId_example,
    // string (optional)
    scopeResourceType: scopeResourceType_example,
    // string (optional)
    scopeResourceId: scopeResourceId_example,
  } satisfies AclListEntriesRequest;

  try {
    const data = await api.aclListEntries(body);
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
| **resourceType** | `IAM_USER`, `IAM_TEAM`, `IAM_POSITION`, `IAM_ROLE`, `KB_CATEGORY`, `SYS_CONFIG`, `OAUTH2_CLIENT` |  | [Defaults to `undefined`] [Enum: IAM_USER, IAM_TEAM, IAM_POSITION, IAM_ROLE, KB_CATEGORY, SYS_CONFIG, OAUTH2_CLIENT] |
| **resourceId** | `string` |  | [Defaults to `undefined`] |
| **scopeResourceType** | `string` |  | [Optional] [Defaults to `&#39;NONE&#39;`] |
| **scopeResourceId** | `string` |  | [Optional] [Defaults to `&#39;0&#39;`] |

### Return type

[**Array&lt;AclEntryResponse&gt;**](AclEntryResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclListRoles

> Array&lt;RoleResponse&gt; aclListRoles()

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclListRolesRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  try {
    const data = await api.aclListRoles();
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

[**Array&lt;RoleResponse&gt;**](RoleResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclResolve

> AclResolveResponse aclResolve(resourceType, resourceId, subjectType, subjectId)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclResolveRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // 'IAM_USER' | 'IAM_TEAM' | 'IAM_POSITION' | 'IAM_ROLE' | 'KB_CATEGORY' | 'SYS_CONFIG' | 'OAUTH2_CLIENT'
    resourceType: resourceType_example,
    // string
    resourceId: resourceId_example,
    // 'USER' | 'TEAM' | 'CLIENT'
    subjectType: subjectType_example,
    // string
    subjectId: subjectId_example,
  } satisfies AclResolveRequest;

  try {
    const data = await api.aclResolve(body);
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
| **resourceType** | `IAM_USER`, `IAM_TEAM`, `IAM_POSITION`, `IAM_ROLE`, `KB_CATEGORY`, `SYS_CONFIG`, `OAUTH2_CLIENT` |  | [Defaults to `undefined`] [Enum: IAM_USER, IAM_TEAM, IAM_POSITION, IAM_ROLE, KB_CATEGORY, SYS_CONFIG, OAUTH2_CLIENT] |
| **resourceId** | `string` |  | [Defaults to `undefined`] |
| **subjectType** | `USER`, `TEAM`, `CLIENT` |  | [Defaults to `undefined`] [Enum: USER, TEAM, CLIENT] |
| **subjectId** | `string` |  | [Defaults to `undefined`] |

### Return type

[**AclResolveResponse**](AclResolveResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

## aclUpdateRolePermissions

> aclUpdateRolePermissions(id, roleUpdatePermissionsRequest)

### Example

```ts
import {
  Configuration,
  AclControllerApi,
} from '@wxcount/iam-client';
import type { AclUpdateRolePermissionsRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new AclControllerApi();

  const body = {
    // string
    id: id_example,
    // RoleUpdatePermissionsRequest
    roleUpdatePermissionsRequest: ...,
  } satisfies AclUpdateRolePermissionsRequest;

  try {
    const data = await api.aclUpdateRolePermissions(body);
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
| **id** | `string` |  | [Defaults to `undefined`] |
| **roleUpdatePermissionsRequest** | [RoleUpdatePermissionsRequest](RoleUpdatePermissionsRequest.md) |  | |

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
