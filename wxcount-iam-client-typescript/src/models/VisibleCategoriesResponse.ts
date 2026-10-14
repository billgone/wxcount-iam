/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface VisibleCategoriesResponse {

    unfiltered?: boolean;

    visibleCategoryIds?: Array<number>;
}

export function instanceOfVisibleCategoriesResponse(value: object): value is VisibleCategoriesResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function VisibleCategoriesResponseFromJSON(json: any): VisibleCategoriesResponse {
    return VisibleCategoriesResponseFromJSONTyped(json, false);
}

export function VisibleCategoriesResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): VisibleCategoriesResponse {
    if (json == null) {
        return json;
    }
    return {

        'unfiltered': json['unfiltered'] == null ? undefined : json['unfiltered'],
        'visibleCategoryIds': json['visibleCategoryIds'] == null ? undefined : json['visibleCategoryIds'],
    };
}

export function VisibleCategoriesResponseToJSON(json: any): VisibleCategoriesResponse {
    return VisibleCategoriesResponseToJSONTyped(json, false);
}

export function VisibleCategoriesResponseToJSONTyped(value?: VisibleCategoriesResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'unfiltered': value['unfiltered'],
        'visibleCategoryIds': value['visibleCategoryIds'],
    };
}
