/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface EvictAclCacheResponse {

    tenantCode?: string;
}

export function instanceOfEvictAclCacheResponse(value: object): value is EvictAclCacheResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function EvictAclCacheResponseFromJSON(json: any): EvictAclCacheResponse {
    return EvictAclCacheResponseFromJSONTyped(json, false);
}

export function EvictAclCacheResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): EvictAclCacheResponse {
    if (json == null) {
        return json;
    }
    return {

        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function EvictAclCacheResponseToJSON(json: any): EvictAclCacheResponse {
    return EvictAclCacheResponseToJSONTyped(json, false);
}

export function EvictAclCacheResponseToJSONTyped(value?: EvictAclCacheResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'tenantCode': value['tenantCode'],
    };
}
