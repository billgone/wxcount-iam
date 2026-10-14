# RegisterResponse

## Properties

Name | Type
------------ | -------------
`email` | string
`roles` | Array&lt;string&gt;
`tenantCode` | string
`userId` | string
`username` | string

## Example

```typescript
import type { RegisterResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "email": null,
  "roles": null,
  "tenantCode": null,
  "userId": null,
  "username": null,
} satisfies RegisterResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RegisterResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
