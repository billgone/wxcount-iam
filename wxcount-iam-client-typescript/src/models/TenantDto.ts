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

export interface TenantDto {

    billingPlan?: string;

    brandConfig?: JsonNode;

    code?: string;

    name?: string;

    status?: string;
}

export function instanceOfTenantDto(value: object): value is TenantDto {
    const v = value as Record<string, unknown>;
    return true;
}

export function TenantDtoFromJSON(json: any): TenantDto {
    return TenantDtoFromJSONTyped(json, false);
}

export function TenantDtoFromJSONTyped(json: any, ignoreDiscriminator: boolean): TenantDto {
    if (json == null) {
        return json;
    }
    return {

        'billingPlan': json['billingPlan'] == null ? undefined : json['billingPlan'],
        'brandConfig': json['brandConfig'] == null ? undefined : JsonNodeFromJSON(json['brandConfig']),
        'code': json['code'] == null ? undefined : json['code'],
        'name': json['name'] == null ? undefined : json['name'],
        'status': json['status'] == null ? undefined : json['status'],
    };
}

export function TenantDtoToJSON(json: any): TenantDto {
    return TenantDtoToJSONTyped(json, false);
}

export function TenantDtoToJSONTyped(value?: TenantDto | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'billingPlan': value['billingPlan'],
        'brandConfig': JsonNodeToJSON(value['brandConfig']),
        'code': value['code'],
        'name': value['name'],
        'status': value['status'],
    };
}
