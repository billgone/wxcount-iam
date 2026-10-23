/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TenantLifecycleResponse {

    deprovisionRequestId?: number;

    status?: string;

    tenantCode?: string;
}

export function instanceOfTenantLifecycleResponse(value: object): value is TenantLifecycleResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function TenantLifecycleResponseFromJSON(json: any): TenantLifecycleResponse {
    return TenantLifecycleResponseFromJSONTyped(json, false);
}

export function TenantLifecycleResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): TenantLifecycleResponse {
    if (json == null) {
        return json;
    }
    return {

        'deprovisionRequestId': json['deprovisionRequestId'] == null ? undefined : json['deprovisionRequestId'],
        'status': json['status'] == null ? undefined : json['status'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function TenantLifecycleResponseToJSON(json: any): TenantLifecycleResponse {
    return TenantLifecycleResponseToJSONTyped(json, false);
}

export function TenantLifecycleResponseToJSONTyped(value?: TenantLifecycleResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'deprovisionRequestId': value['deprovisionRequestId'],
        'status': value['status'],
        'tenantCode': value['tenantCode'],
    };
}
