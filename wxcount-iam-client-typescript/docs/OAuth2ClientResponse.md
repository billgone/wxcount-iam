# OAuth2ClientResponse

## Properties

Name | Type
------------ | -------------
`accessTokenTtlSeconds` | number
`clientId` | string
`clientName` | string
`grantTypes` | Array&lt;string&gt;
`scopes` | Array&lt;string&gt;
`status` | string
`tenantCode` | string

## Example

```typescript
import type { OAuth2ClientResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "accessTokenTtlSeconds": null,
  "clientId": null,
  "clientName": null,
  "grantTypes": null,
  "scopes": null,
  "status": null,
  "tenantCode": null,
} satisfies OAuth2ClientResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as OAuth2ClientResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
