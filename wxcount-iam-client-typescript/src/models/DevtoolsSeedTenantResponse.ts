/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface DevtoolsSeedTenantResponse {

    tenantCode?: string;
}

export function instanceOfDevtoolsSeedTenantResponse(value: object): value is DevtoolsSeedTenantResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function DevtoolsSeedTenantResponseFromJSON(json: any): DevtoolsSeedTenantResponse {
    return DevtoolsSeedTenantResponseFromJSONTyped(json, false);
}

export function DevtoolsSeedTenantResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): DevtoolsSeedTenantResponse {
    if (json == null) {
        return json;
    }
    return {

        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function DevtoolsSeedTenantResponseToJSON(json: any): DevtoolsSeedTenantResponse {
    return DevtoolsSeedTenantResponseToJSONTyped(json, false);
}

export function DevtoolsSeedTenantResponseToJSONTyped(value?: DevtoolsSeedTenantResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'tenantCode': value['tenantCode'],
    };
}
