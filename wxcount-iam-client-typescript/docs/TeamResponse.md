# TeamResponse

## Properties

Name | Type
------------ | -------------
`code` | string
`id` | string
`isBuiltin` | boolean
`name` | string
`parentId` | string
`path` | string

## Example

```typescript
import type { TeamResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "code": null,
  "id": null,
  "isBuiltin": null,
  "name": null,
  "parentId": null,
  "path": null,
} satisfies TeamResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as TeamResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
