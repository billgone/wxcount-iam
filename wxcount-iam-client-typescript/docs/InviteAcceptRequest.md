# InviteAcceptRequest

## Properties

Name | Type
------------ | -------------
`password` | string
`tenantCode` | string
`token` | string
`username` | string

## Example

```typescript
import type { InviteAcceptRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "password": null,
  "tenantCode": null,
  "token": null,
  "username": null,
} satisfies InviteAcceptRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as InviteAcceptRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
