# BusinessStatusRequest

## Properties

Name | Type
------------ | -------------
`currentStep` | number
`detail` | string
`status` | string

## Example

```typescript
import type { BusinessStatusRequest } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "currentStep": null,
  "detail": null,
  "status": null,
} satisfies BusinessStatusRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as BusinessStatusRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
