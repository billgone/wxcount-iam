# TeamTreeNodeResponse

## Properties

Name | Type
------------ | -------------
`children` | [Array&lt;TeamTreeNodeResponse&gt;](TeamTreeNodeResponse.md)
`code` | string
`id` | string
`isBuiltin` | boolean
`name` | string
`parentId` | string
`path` | string

## Example

```typescript
import type { TeamTreeNodeResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "children": null,
  "code": null,
  "id": null,
  "isBuiltin": null,
  "name": null,
  "parentId": null,
  "path": null,
} satisfies TeamTreeNodeResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as TeamTreeNodeResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
