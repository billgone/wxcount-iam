/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResolveResponse {

    allowed?: boolean;
}

export function instanceOfResolveResponse(value: object): value is ResolveResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ResolveResponseFromJSON(json: any): ResolveResponse {
    return ResolveResponseFromJSONTyped(json, false);
}

export function ResolveResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveResponse {
    if (json == null) {
        return json;
    }
    return {

        'allowed': json['allowed'] == null ? undefined : json['allowed'],
    };
}

export function ResolveResponseToJSON(json: any): ResolveResponse {
    return ResolveResponseToJSONTyped(json, false);
}

export function ResolveResponseToJSONTyped(value?: ResolveResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'allowed': value['allowed'],
    };
}
