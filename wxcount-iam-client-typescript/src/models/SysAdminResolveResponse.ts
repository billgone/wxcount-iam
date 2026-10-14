/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface SysAdminResolveResponse {

    userId?: string;
}

export function instanceOfSysAdminResolveResponse(value: object): value is SysAdminResolveResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function SysAdminResolveResponseFromJSON(json: any): SysAdminResolveResponse {
    return SysAdminResolveResponseFromJSONTyped(json, false);
}

export function SysAdminResolveResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): SysAdminResolveResponse {
    if (json == null) {
        return json;
    }
    return {

        'userId': json['userId'] == null ? undefined : json['userId'],
    };
}

export function SysAdminResolveResponseToJSON(json: any): SysAdminResolveResponse {
    return SysAdminResolveResponseToJSONTyped(json, false);
}

export function SysAdminResolveResponseToJSONTyped(value?: SysAdminResolveResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'userId': value['userId'],
    };
}
