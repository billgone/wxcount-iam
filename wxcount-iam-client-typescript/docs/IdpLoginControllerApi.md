# IdpLoginControllerApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**login**](IdpLoginControllerApi.md#login) | **POST** /idp/api/login |  |
| [**loginPage**](IdpLoginControllerApi.md#loginpage) | **GET** /idp/login |  |

## login

> object login(idpLoginRequest)

### Example

```ts
import {
  Configuration,
  IdpLoginControllerApi,
} from '@wxcount/iam-client';
import type { LoginRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new IdpLoginControllerApi();

  const body = {
    // IdpLoginRequest
    idpLoginRequest: ...,
  } satisfies LoginRequest;

  try {
    const data = await api.login(body);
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
| **idpLoginRequest** | [IdpLoginRequest](IdpLoginRequest.md) |  | |

### Return type

**object**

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

## loginPage

> string loginPage(csrfToken)

### Example

```ts
import {
  Configuration,
  IdpLoginControllerApi,
} from '@wxcount/iam-client';
import type { LoginPageRequest } from '@wxcount/iam-client';

async function example() {
  console.log("🚀 Testing @wxcount/iam-client SDK...");
  const api = new IdpLoginControllerApi();

  const body = {
    // CsrfToken
    csrfToken: ...,
  } satisfies LoginPageRequest;

  try {
    const data = await api.loginPage(body);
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
| **csrfToken** | [](.md) |  | [Defaults to `undefined`] |

### Return type

**string**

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
