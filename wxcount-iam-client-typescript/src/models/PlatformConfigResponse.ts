/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { JsonNode } from './JsonNode';
import {
    JsonNodeFromJSON,
    JsonNodeFromJSONTyped,
    JsonNodeToJSON,
    JsonNodeToJSONTyped,
} from './JsonNode';

export interface PlatformConfigResponse {

    configKey?: string;

    configValue?: JsonNode;

    description?: string;

    id?: number;

    updatedAt?: string;
}

export function instanceOfPlatformConfigResponse(value: object): value is PlatformConfigResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function PlatformConfigResponseFromJSON(json: any): PlatformConfigResponse {
    return PlatformConfigResponseFromJSONTyped(json, false);
}

export function PlatformConfigResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): PlatformConfigResponse {
    if (json == null) {
        return json;
    }
    return {

        'configKey': json['configKey'] == null ? undefined : json['configKey'],
        'configValue': json['configValue'] == null ? undefined : JsonNodeFromJSON(json['configValue']),
        'description': json['description'] == null ? undefined : json['description'],
        'id': json['id'] == null ? undefined : json['id'],
        'updatedAt': json['updatedAt'] == null ? undefined : json['updatedAt'],
    };
}

export function PlatformConfigResponseToJSON(json: any): PlatformConfigResponse {
    return PlatformConfigResponseToJSONTyped(json, false);
}

export function PlatformConfigResponseToJSONTyped(value?: PlatformConfigResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'configKey': value['configKey'],
        'configValue': JsonNodeToJSON(value['configValue']),
        'description': value['description'],
        'id': value['id'],
        'updatedAt': value['updatedAt'],
    };
}
