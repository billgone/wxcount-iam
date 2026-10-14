/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ResolveRequest {

    permission: string;

    resourceId: string;

    resourceType: string;

    scopeResourceId?: string;

    scopeResourceType?: string;

    subjectUserId: string;

    tenantCode: string;
}

export function instanceOfResolveRequest(value: object): value is ResolveRequest {
    const v = value as Record<string, unknown>;
    if (!('permission' in value) || v['permission'] === undefined) return false;
    if (!('resourceId' in value) || v['resourceId'] === undefined) return false;
    if (!('resourceType' in value) || v['resourceType'] === undefined) return false;
    if (!('subjectUserId' in value) || v['subjectUserId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    return true;
}

export function ResolveRequestFromJSON(json: any): ResolveRequest {
    return ResolveRequestFromJSONTyped(json, false);
}

export function ResolveRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveRequest {
    if (json == null) {
        return json;
    }
    return {

        'permission': json['permission'],
        'resourceId': json['resourceId'],
        'resourceType': json['resourceType'],
        'scopeResourceId': json['scopeResourceId'] == null ? undefined : json['scopeResourceId'],
        'scopeResourceType': json['scopeResourceType'] == null ? undefined : json['scopeResourceType'],
        'subjectUserId': json['subjectUserId'],
        'tenantCode': json['tenantCode'],
    };
}

export function ResolveRequestToJSON(json: any): ResolveRequest {
    return ResolveRequestToJSONTyped(json, false);
}

export function ResolveRequestToJSONTyped(value?: ResolveRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'permission': value['permission'],
        'resourceId': value['resourceId'],
        'resourceType': value['resourceType'],
        'scopeResourceId': value['scopeResourceId'],
        'scopeResourceType': value['scopeResourceType'],
        'subjectUserId': value['subjectUserId'],
        'tenantCode': value['tenantCode'],
    };
}
