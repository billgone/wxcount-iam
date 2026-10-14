# JsonNode

## Properties

Name | Type
------------ | -------------
`array` | boolean
`bigDecimal` | boolean
`bigInteger` | boolean
`binary` | boolean
`_boolean` | boolean
`container` | boolean
`_double` | boolean
`embeddedValue` | boolean
`empty` | boolean
`_float` | boolean
`floatingPointNumber` | boolean
`_int` | boolean
`integralNumber` | boolean
`_long` | boolean
`missingNode` | boolean
`nodeType` | string
`_null` | boolean
`number` | boolean
`object` | boolean
`pojo` | boolean
`_short` | boolean
`string` | boolean
`textual` | boolean
`valueNode` | boolean

## Example

```typescript
import type { JsonNode } from '@wxcount/iam-client'

// TODO: Update the object below with actual values
const example = {
  "array": null,
  "bigDecimal": null,
  "bigInteger": null,
  "binary": null,
  "_boolean": null,
  "container": null,
  "_double": null,
  "embeddedValue": null,
  "empty": null,
  "_float": null,
  "floatingPointNumber": null,
  "_int": null,
  "integralNumber": null,
  "_long": null,
  "missingNode": null,
  "nodeType": null,
  "_null": null,
  "number": null,
  "object": null,
  "pojo": null,
  "_short": null,
  "string": null,
  "textual": null,
  "valueNode": null,
} satisfies JsonNode

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as JsonNode
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)
