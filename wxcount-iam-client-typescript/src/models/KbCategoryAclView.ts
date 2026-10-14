/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface KbCategoryAclView {

    effectiveOwnerTeamId?: string;

    id: number;

    ownerTeamId?: string;

    ownerUserId?: string;

    path: string;
}

export function instanceOfKbCategoryAclView(value: object): value is KbCategoryAclView {
    const v = value as Record<string, unknown>;
    if (!('id' in value) || v['id'] === undefined) return false;
    if (!('path' in value) || v['path'] === undefined) return false;
    return true;
}

export function KbCategoryAclViewFromJSON(json: any): KbCategoryAclView {
    return KbCategoryAclViewFromJSONTyped(json, false);
}

export function KbCategoryAclViewFromJSONTyped(json: any, ignoreDiscriminator: boolean): KbCategoryAclView {
    if (json == null) {
        return json;
    }
    return {

        'effectiveOwnerTeamId': json['effectiveOwnerTeamId'] == null ? undefined : json['effectiveOwnerTeamId'],
        'id': json['id'],
        'ownerTeamId': json['ownerTeamId'] == null ? undefined : json['ownerTeamId'],
        'ownerUserId': json['ownerUserId'] == null ? undefined : json['ownerUserId'],
        'path': json['path'],
    };
}

export function KbCategoryAclViewToJSON(json: any): KbCategoryAclView {
    return KbCategoryAclViewToJSONTyped(json, false);
}

export function KbCategoryAclViewToJSONTyped(value?: KbCategoryAclView | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'effectiveOwnerTeamId': value['effectiveOwnerTeamId'],
        'id': value['id'],
        'ownerTeamId': value['ownerTeamId'],
        'ownerUserId': value['ownerUserId'],
        'path': value['path'],
    };
}
