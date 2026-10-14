/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResolveCheck {

    permission: string;

    resourceId: string;

    resourceType: string;

    scopeResourceId?: string;

    scopeResourceType?: string;
}

export function instanceOfResolveCheck(value: object): value is ResolveCheck {
    const v = value as Record<string, unknown>;
    if (!('permission' in value) || v['permission'] === undefined) return false;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    return true;
}

export function ResolveCheckFromJSON(json: any): ResolveCheck {
    return ResolveCheckFromJSONTyped(json, false);
}

export function ResolveCheckFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveCheck {
    if (json == null) {
        return json;
    }
    return {

        'permission': json['permission'],
        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'scopeResourceId': json['scopeResourceId'] == null ? undefined : json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'] == null ? undefined : json['scopeResourceType'],
    };
}

export function ResolveCheckToJSON(json: any): ResolveCheck {
    return ResolveCheckToJSONTyped(json, false);
}

export function ResolveCheckToJSONTyped(value?: ResolveCheck | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'permission': value['permission'],
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
    };
}
