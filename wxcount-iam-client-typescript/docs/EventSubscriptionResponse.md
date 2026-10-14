# EventSubscriptionResponse

## Properties

Name | Type
------------ | -------------
`callbackUrl` | string
`eventTypes` | Array&lt;string&gt;
`id` | string
`status` | string

## Example

```typescript
import type { EventSubscriptionResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "callbackUrl": null,
  "eventTypes": null,
  "id": null,
  "status": null,
} satisfies EventSubscriptionResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as EventSubscriptionResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
