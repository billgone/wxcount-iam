/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { TeamBrief } from './TeamBrief';
import {
    TeamBriefFromJSON,
    TeamBriefFromJSONTyped,
    TeamBriefToJSON,
    TeamBriefToJSONTyped,
} from './TeamBrief';

export interface UserDirectoryResponse {

    displayName?: string;

    id?: string;

    isAdmin?: boolean;

    primaryEmail?: string;

    roles?: Array<string>;

    status?: UserDirectoryResponseStatusEnum;

    teams?: Array<TeamBrief>;

    username?: string;
}

export const UserDirectoryResponseStatusEnum = {
    Active: 'active',
    Inactive: 'inactive'
} as const;
export type UserDirectoryResponseStatusEnum = typeof UserDirectoryResponseStatusEnum[keyof typeof UserDirectoryResponseStatusEnum];

export function instanceOfUserDirectoryResponse(value: object): value is UserDirectoryResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function UserDirectoryResponseFromJSON(json: any): UserDirectoryResponse {
    return UserDirectoryResponseFromJSONTyped(json, false);
}

export function UserDirectoryResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): UserDirectoryResponse {
    if (json == null) {
        return json;
    }
    return {

        'displayName': json['displayName'] == null ? undefined : json['displayName'],
        'id': json['id'] == null ? undefined : json['id'],
        'isAdmin': json['isAdmin'] == null ? undefined : json['isAdmin'],
        'primaryEmail': json['primaryEmail'] == null ? undefined : json['primaryEmail'],
        'roles': json['roles'] == null ? undefined : json['roles'],
        'status': json['status'] == null ? undefined : json['status'],
        'teams': json['teams'] == null ? undefined : ((json['teams'] as Array<any>).map(TeamBriefFromJSON)),
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function UserDirectoryResponseToJSON(json: any): UserDirectoryResponse {
    return UserDirectoryResponseToJSONTyped(json, false);
}

export function UserDirectoryResponseToJSONTyped(value?: UserDirectoryResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'displayName': value['displayName'],
        'id': value['id'],
        'isAdmin': value['isAdmin'],
        'primaryEmail': value['primaryEmail'],
        'roles': value['roles'],
        'status': value['status'],
        'teams': value['teams'] == null ? undefined : ((value['teams'] as Array<any>).map(TeamBriefToJSON)),
        'username': value['username'],
    };
}
