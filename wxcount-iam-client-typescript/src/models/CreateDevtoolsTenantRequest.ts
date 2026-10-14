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

export interface CreateDevtoolsTenantRequest {

    brandConfig?: JsonNode;

    tenantCode: string;

    tenantName: string;
}

export function instanceOfCreateDevtoolsTenantRequest(value: object): value is CreateDevtoolsTenantRequest {
    const v = value as Record<string, unknown>;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    if (!('tenantName' in value) || v['tenantName'] === undefined) return false;
    return true;
}

export function CreateDevtoolsTenantRequestFromJSON(json: any): CreateDevtoolsTenantRequest {
    return CreateDevtoolsTenantRequestFromJSONTyped(json, false);
}

export function CreateDevtoolsTenantRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): CreateDevtoolsTenantRequest {
    if (json == null) {
        return json;
    }
    return {

        'brandConfig': json['brandConfig'] == null ? undefined : JsonNodeFromJSON(json['brandConfig']),
        'tenantCode': json['tenantCode'],
        'tenantName': json['tenantName'],
    };
}

export function CreateDevtoolsTenantRequestToJSON(json: any): CreateDevtoolsTenantRequest {
    return CreateDevtoolsTenantRequestToJSONTyped(json, false);
}

export function CreateDevtoolsTenantRequestToJSONTyped(value?: CreateDevtoolsTenantRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'brandConfig': JsonNodeToJSON(value['brandConfig']),
        'tenantCode': value['tenantCode'],
        'tenantName': value['tenantName'],
    };
}
