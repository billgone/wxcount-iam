/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { KbCategoryAclView } from './KbCategoryAclView';
import {
    KbCategoryAclViewFromJSON,
    KbCategoryAclViewFromJSONTyped,
    KbCategoryAclViewToJSON,
    KbCategoryAclViewToJSONTyped,
} from './KbCategoryAclView';

export interface ResolveViewsRequest {

    subjectUserId: string;

    tenantCode: string;

    views: Array<KbCategoryAclView>;
}

export function instanceOfResolveViewsRequest(value: object): value is ResolveViewsRequest {
    const v = value as Record<string, unknown>;
    if (!('subjectUserId' in value) || v['subjectUserId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    if (!('views' in value) || v['views'] === undefined) return false;
    return true;
}

export function ResolveViewsRequestFromJSON(json: any): ResolveViewsRequest {
    return ResolveViewsRequestFromJSONTyped(json, false);
}

export function ResolveViewsRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): ResolveViewsRequest {
    if (json == null) {
        return json;
    }
    return {

        'subjectUserId': json['subjectUserId'],
        'tenantCode': json['tenantCode'],
        'views': ((json['views'] as Array<any>).map(KbCategoryAclViewFromJSON)),
    };
}

export function ResolveViewsRequestToJSON(json: any): ResolveViewsRequest {
    return ResolveViewsRequestToJSONTyped(json, false);
}

export function ResolveViewsRequestToJSONTyped(value?: ResolveViewsRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'subjectUserId': value['subjectUserId'],
        'tenantCode': value['tenantCode'],
        'views': ((value['views'] as Array<any>).map(KbCategoryAclViewToJSON)),
    };
}
