# UpsertOAuth2ClientRequest

## Properties

Name | Type
------------ | -------------
`accessTokenTtlSeconds` | number
`clientId` | string
`clientSecret` | string
`grantTypes` | Array&lt;string&gt;
`scopes` | Array&lt;string&gt;
`tenantCode` | string

## Example

```typescript
import type { UpsertOAuth2ClientRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "accessTokenTtlSeconds": null,
  "clientId": null,
  "clientSecret": null,
  "grantTypes": null,
  "scopes": null,
  "tenantCode": null,
} satisfies UpsertOAuth2ClientRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpsertOAuth2ClientRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
