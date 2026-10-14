/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface AclCascadeResponse {

    count?: number;
}

export function instanceOfAclCascadeResponse(value: object): value is AclCascadeResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function AclCascadeResponseFromJSON(json: any): AclCascadeResponse {
    return AclCascadeResponseFromJSONTyped(json, false);
}

export function AclCascadeResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclCascadeResponse {
    if (json == null) {
        return json;
    }
    return {

        'count': json['count'] == null ? undefined : json['count'],
    };
}

export function AclCascadeResponseToJSON(json: any): AclCascadeResponse {
    return AclCascadeResponseToJSONTyped(json, false);
}

export function AclCascadeResponseToJSONTyped(value?: AclCascadeResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'count': value['count'],
    };
}
