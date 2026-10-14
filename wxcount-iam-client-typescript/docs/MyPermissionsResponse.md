# MyPermissionsResponse

## Properties

Name | Type
------------ | -------------
`permissions` | Array&lt;string&gt;
`rootTeamId` | string

## Example

```typescript
import type { MyPermissionsResponse } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "permissions": null,
  "rootTeamId": null,
} satisfies MyPermissionsResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as MyPermissionsResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
