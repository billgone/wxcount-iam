/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface EvictAclCacheRequest {

    tenantCode: string;
}

export function instanceOfEvictAclCacheRequest(value: object): value is EvictAclCacheRequest {
    const v = value as Record<string, unknown>;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function EvictAclCacheRequestFromJSON(json: any): EvictAclCacheRequest {
    return EvictAclCacheRequestFromJSONTyped(json, false);
}

export function EvictAclCacheRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): EvictAclCacheRequest {
    if (json == null) {
        return json;
    }
    return {

        'tenantCode': json['tenantCode'],
    };
}

export function EvictAclCacheRequestToJSON(json: any): EvictAclCacheRequest {
    return EvictAclCacheRequestToJSONTyped(json, false);
}

export function EvictAclCacheRequestToJSONTyped(value?: EvictAclCacheRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'tenantCode': value['tenantCode'],
    };
}
