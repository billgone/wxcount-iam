/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface DevtoolsProvisionTenantResponse {

    quotaDefaults?: { [key: string]: string; };

    requestId?: number;

    tenantCode?: string;
}

export function instanceOfDevtoolsProvisionTenantResponse(value: object): value is DevtoolsProvisionTenantResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function DevtoolsProvisionTenantResponseFromJSON(json: any): DevtoolsProvisionTenantResponse {
    return DevtoolsProvisionTenantResponseFromJSONTyped(json, false);
}

export function DevtoolsProvisionTenantResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): DevtoolsProvisionTenantResponse {
    if (json == null) {
        return json;
    }
    return {

        'quotaDefaults': json['quotaDefaults'] == null ? undefined : json['quotaDefaults'],
        'requestId': json['requestId'] == null ? undefined : json['requestId'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function DevtoolsProvisionTenantResponseToJSON(json: any): DevtoolsProvisionTenantResponse {
    return DevtoolsProvisionTenantResponseToJSONTyped(json, false);
}

export function DevtoolsProvisionTenantResponseToJSONTyped(value?: DevtoolsProvisionTenantResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'quotaDefaults': value['quotaDefaults'],
        'requestId': value['requestId'],
        'tenantCode': value['tenantCode'],
    };
}
