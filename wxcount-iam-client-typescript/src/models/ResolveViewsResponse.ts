/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResolveViewsResponse {

    codesPerView?: Array<Set<string>>;
}

export function instanceOfResolveViewsResponse(value: object): value is ResolveViewsResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ResolveViewsResponseFromJSON(json: any): ResolveViewsResponse {
    return ResolveViewsResponseFromJSONTyped(json, false);
}

export function ResolveViewsResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveViewsResponse {
    if (json == null) {
        return json;
    }
    return {

        'codesPerView': json['codesPerView'] == null ? undefined : json['codesPerView'],
    };
}

export function ResolveViewsResponseToJSON(json: any): ResolveViewsResponse {
    return ResolveViewsResponseToJSONTyped(json, false);
}

export function ResolveViewsResponseToJSONTyped(value?: ResolveViewsResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'codesPerView': value['codesPerView'],
    };
}
