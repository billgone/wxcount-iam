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

export interface VisibleCategoriesRequest {

    subjectUserId: string;

    tenantCode: string;

    views: Array<KbCategoryAclView>;
}

export function instanceOfVisibleCategoriesRequest(value: object): value is VisibleCategoriesRequest {
    const v = value as Record<string, unknown>;
    if (!('subjectUserId' in value) || v['subjectUserId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    if (!('views' in value) || v['views'] === undefined) return false;
    return true;
}

export function VisibleCategoriesRequestFromJSON(json: any): VisibleCategoriesRequest {
    return VisibleCategoriesRequestFromJSONTyped(json, false);
}

export function VisibleCategoriesRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): VisibleCategoriesRequest {
    if (json == null) {
        return json;
    }
    return {

        'subjectUserId': json['subjectUserId'],
        'tenantCode': json['tenantCode'],
        'views': ((json['views'] as Array<any>).map(KbCategoryAclViewFromJSON)),
    };
}

export function VisibleCategoriesRequestToJSON(json: any): VisibleCategoriesRequest {
    return VisibleCategoriesRequestToJSONTyped(json, false);
}

export function VisibleCategoriesRequestToJSONTyped(value?: VisibleCategoriesRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'subjectUserId': value['subjectUserId'],
        'tenantCode': value['tenantCode'],
        'views': ((value['views'] as Array<any>).map(KbCategoryAclViewToJSON)),
    };
}
