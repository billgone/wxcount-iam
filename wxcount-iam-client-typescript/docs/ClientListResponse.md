# ClientListResponse

## Properties

Name | Type
------------ | -------------
`clientId` | string
`id` | string
`name` | string
`status` | string

## Example

```typescript
import type { ClientListResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "clientId": null,
  "id": null,
  "name": null,
  "status": null,
} satisfies ClientListResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ClientListResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
