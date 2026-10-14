/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclInvalidateViewRequest {

    tenantCode: string;
}

export function instanceOfAclInvalidateViewRequest(value: object): value is AclInvalidateViewRequest {
    const v = value as Record<string, unknown>;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function AclInvalidateViewRequestFromJSON(json: any): AclInvalidateViewRequest {
    return AclInvalidateViewRequestFromJSONTyped(json, false);
}

export function AclInvalidateViewRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclInvalidateViewRequest {
    if (json == null) {
        return json;
    }
    return {

        'tenantCode': json['tenantCode'],
    };
}

export function AclInvalidateViewRequestToJSON(json: any): AclInvalidateViewRequest {
    return AclInvalidateViewRequestToJSONTyped(json, false);
}

export function AclInvalidateViewRequestToJSONTyped(value?: AclInvalidateViewRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'tenantCode': value['tenantCode'],
    };
}
